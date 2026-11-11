package com.example.expensetracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.expensetracker.adapter.CategoryAdapter;
import com.example.expensetracker.databinding.DialogCategoryBinding;
import com.example.expensetracker.databinding.FragmentCategoryBinding;
import com.example.expensetracker.model.Category;
import com.google.android.material.snackbar.Snackbar;
import java.util.List;

// Pattern based on: HCI Worksheet (Fragments, RecyclerView, AlertDialog)
// Source: Claude (AI tool). Adapted by: <your name>. Changes: <what you changed>
public class CategoryFragment extends Fragment {

    // Colour names (strings.xml) and the matching colours from colors.xml, same order
    private static final int[] COLOUR_RES = {R.color.primary, R.color.secondary,
            R.color.primary_dark, R.color.text_secondary, R.color.expense, R.color.income};

    private FragmentCategoryBinding binding;
    private AppDatabase db;
    private CategoryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCategoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AppDatabase.getInstance(requireContext());

        adapter = new CategoryAdapter(new CategoryAdapter.Listener() {
            @Override
            public void onEdit(Category c) {
                showCategoryDialog(c);
            }

            @Override
            public void onDelete(Category c) {
                confirmDelete(c);
            }
        });
        binding.rvCategories.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvCategories.setAdapter(adapter);
        binding.fabAddCategory.setOnClickListener(v -> showCategoryDialog(null));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCategories();
    }

    // Database work runs on a background thread, the screen updates on the UI thread
    private void loadCategories() {
        AppDatabase.databaseExecutor.execute(() -> {
            // First run: start with the same categories the Add screen used before
            if (db.categoryDao().getCount() == 0) {
                String[] defaults = {"Food", "Transport", "Bills", "Shopping", "Health", "Salary", "Other"};
                for (int i = 0; i < defaults.length; i++) {
                    insertCategory(defaults[i], COLOUR_RES[i % COLOUR_RES.length]);
                }
            }
            List<Category> list = db.categoryDao().getAll();
            if (getActivity() == null) return;
            requireActivity().runOnUiThread(() -> showList(list));
        });
    }

    private void showList(List<Category> list) {
        if (binding == null) return;
        adapter.setData(list);
        binding.tvCategoryEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void insertCategory(String name, int colourRes) {
        Category c = new Category();
        c.name = name;
        c.colour = hexOf(colourRes);
        db.categoryDao().insert(c);
    }

    private String hexOf(int colourRes) {
        return String.format("#%06X", 0xFFFFFF & ContextCompat.getColor(requireContext(), colourRes));
    }

    // existing == null means Add mode
    private void showCategoryDialog(@Nullable Category existing) {
        DialogCategoryBinding d = DialogCategoryBinding.inflate(getLayoutInflater());
        String[] names = getResources().getStringArray(R.array.category_colour_names);
        d.actCategoryColour.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, names));
        d.actCategoryColour.setText(names[0], false);

        if (existing != null) {
            d.etCategoryName.setText(existing.name);
            for (int i = 0; i < COLOUR_RES.length; i++) {
                if (hexOf(COLOUR_RES[i]).equalsIgnoreCase(existing.colour)) {
                    d.actCategoryColour.setText(names[i], false);
                }
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(existing == null ? R.string.add_category : R.string.edit_category)
                .setView(d.getRoot())
                .setPositiveButton(R.string.save, null)   // set below so validation can keep it open
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        dialog.setOnShowListener(x -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String name = d.etCategoryName.getText().toString().trim();
                    if (name.isEmpty()) {
                        d.tilCategoryName.setError(getString(R.string.error_category_name));
                        return;
                    }
                    int colourIndex = 0;
                    String chosen = d.actCategoryColour.getText().toString();
                    for (int i = 0; i < names.length; i++) {
                        if (names[i].equals(chosen)) colourIndex = i;
                    }
                    saveCategory(existing, name, hexOf(COLOUR_RES[colourIndex]));
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private void saveCategory(@Nullable Category existing, String name, String colour) {
        AppDatabase.databaseExecutor.execute(() -> {
            if (existing == null) {
                Category c = new Category();
                c.name = name;
                c.colour = colour;
                db.categoryDao().insert(c);
            } else {
                existing.name = name;
                existing.colour = colour;
                db.categoryDao().update(existing);
            }
            List<Category> list = db.categoryDao().getAll();
            if (getActivity() == null) return;
            requireActivity().runOnUiThread(() -> {
                showList(list);
                Snackbar.make(binding.getRoot(),
                        existing == null ? R.string.saved : R.string.updated,
                        Snackbar.LENGTH_SHORT).show();
            });
        });
    }

    private void confirmDelete(Category c) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_title)
                .setMessage(R.string.category_delete_message)
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        AppDatabase.databaseExecutor.execute(() -> {
                            db.categoryDao().delete(c);
                            List<Category> list = db.categoryDao().getAll();
                            if (getActivity() == null) return;
                            requireActivity().runOnUiThread(() -> {
                                showList(list);
                                Snackbar.make(binding.getRoot(), R.string.deleted,
                                        Snackbar.LENGTH_SHORT).show();
                            });
                        }))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}