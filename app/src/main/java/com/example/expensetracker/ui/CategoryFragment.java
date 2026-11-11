package com.example.expensetracker.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.expensetracker.AppDatabase;
import com.example.expensetracker.R;
import com.example.expensetracker.adapter.CategoryAdapter;
import com.example.expensetracker.dao.CategoryDao;
import com.example.expensetracker.databinding.DialogCategoryEditBinding;
import com.example.expensetracker.databinding.FragmentCategoryBinding;
import com.example.expensetracker.model.Category;

// Source: OpenAI ChatGPT assistance.
// Adapted by: Divakar. Add details of your own changes.
public class CategoryFragment extends Fragment {

    private FragmentCategoryBinding binding;
    private CategoryDao categoryDao;
    private AlertDialog activeDialog;

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentCategoryBinding.inflate(
                inflater, container, false
        );

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        categoryDao = AppDatabase.getInstance(
                requireContext()
        ).categoryDao();

        CategoryAdapter adapter = new CategoryAdapter(
                new CategoryAdapter.Listener() {
                    @Override
                    public void onEdit(Category category) {
                        showCategoryDialog(category);
                    }

                    @Override
                    public void onDelete(Category category) {
                        confirmDelete(category);
                    }
                }
        );

        binding.categoryRecyclerView.setLayoutManager(
                new GridLayoutManager(requireContext(), 1)
        );

        binding.categoryRecyclerView.setAdapter(adapter);

        binding.categoryAddButton.setOnClickListener(
                clickedView -> showCategoryDialog(null)
        );

        categoryDao.getAllCategories().observe(
                getViewLifecycleOwner(),
                categories -> {
                    adapter.submitCategories(categories);

                    boolean empty =
                            categories == null || categories.isEmpty();

                    binding.categoryEmptyText.setVisibility(
                            empty ? View.VISIBLE : View.GONE
                    );
                }
        );
    }

    private void showCategoryDialog(@Nullable Category existing) {
        if (activeDialog != null) {
            activeDialog.dismiss();
        }

        DialogCategoryEditBinding form =
                DialogCategoryEditBinding.inflate(getLayoutInflater());

        String[] colours = getResources().getStringArray(
                R.array.category_colour_values
        );

        if (existing != null) {
            form.categoryNameInput.setText(existing.name);

            for (int i = 0; i < colours.length; i++) {
                if (colours[i].equalsIgnoreCase(existing.colour)) {
                    form.categoryColourSpinner.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(existing == null
                        ? R.string.category_add
                        : R.string.category_edit_title)
                .setView(form.getRoot())
                .setPositiveButton(R.string.category_save, null)
                .setNegativeButton(R.string.category_cancel, null)
                .create();

        activeDialog = dialog;

        dialog.setOnDismissListener(ignored -> {
            if (activeDialog == dialog) {
                activeDialog = null;
            }
        });

        dialog.setOnShowListener(ignored ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(clickedView -> {
                            String name = form.categoryNameInput
                                    .getText().toString().trim();

                            if (name.isEmpty()) {
                                form.categoryNameInput.setError(
                                        getString(
                                                R.string.category_name_required
                                        )
                                );
                                return;
                            }

                            int selected = form.categoryColourSpinner
                                    .getSelectedItemPosition();

                            Category category = new Category(
                                    name, colours[selected]
                            );

                            if (existing != null) {
                                category.id = existing.id;
                            }

                            saveCategory(category, form, dialog);
                        })
        );

        dialog.show();
    }

    private void saveCategory(
            Category category,
            DialogCategoryEditBinding form,
            AlertDialog dialog
    ) {
        View screen = binding.getRoot();
        CategoryDao dao = categoryDao;

        setSaving(dialog, true);

        AppDatabase.databaseExecutor.execute(() -> {
            int message;
            boolean saved = false;
            boolean duplicate = false;

            try {
                saved = dao.saveCategory(category);
                message = saved
                        ? R.string.category_saved
                        : R.string.category_missing;
            } catch (IllegalArgumentException exception) {
                duplicate = true;
                message = R.string.category_duplicate;
            } catch (Exception exception) {
                message = R.string.category_save_failed;
            }

            final int resultMessage = message;
            final boolean resultSaved = saved;
            final boolean resultDuplicate = duplicate;

            mainHandler.post(() -> {
                if (!isCurrentScreen(screen) || !dialog.isShowing()) {
                    return;
                }

                setSaving(dialog, false);

                if (resultSaved) {
                    dialog.dismiss();
                    showMessage(resultMessage);
                } else if (resultDuplicate) {
                    form.categoryNameInput.setError(
                            getString(resultMessage)
                    );
                } else {
                    showMessage(resultMessage);
                }
            });
        });
    }

    private void setSaving(AlertDialog dialog, boolean saving) {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setEnabled(!saving);

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setEnabled(!saving);

        dialog.setCancelable(!saving);
        dialog.setCanceledOnTouchOutside(!saving);
    }

    private void confirmDelete(Category category) {
        if (activeDialog != null) {
            activeDialog.dismiss();
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.category_delete_title)
                .setMessage(getString(
                        R.string.category_delete_message,
                        category.name
                ))
                .setPositiveButton(
                        R.string.category_delete,
                        (ignored, which) -> deleteCategory(category)
                )
                .setNegativeButton(R.string.category_cancel, null)
                .create();

        activeDialog = dialog;

        dialog.setOnDismissListener(ignored -> {
            if (activeDialog == dialog) {
                activeDialog = null;
            }
        });

        dialog.show();
    }

    private void deleteCategory(Category category) {
        View screen = binding.getRoot();
        CategoryDao dao = categoryDao;

        AppDatabase.databaseExecutor.execute(() -> {
            int message;

            try {
                boolean deleted = dao.deleteIfUnused(category);

                message = deleted
                        ? R.string.category_deleted
                        : R.string.category_delete_blocked;
            } catch (Exception exception) {
                message = R.string.category_delete_failed;
            }

            final int resultMessage = message;

            mainHandler.post(() -> {
                if (isCurrentScreen(screen)) {
                    showMessage(resultMessage);
                }
            });
        });
    }

    private boolean isCurrentScreen(View screen) {
        return isAdded()
                && binding != null
                && binding.getRoot() == screen;
    }

    private void showMessage(int message) {
        Toast.makeText(
                requireContext(), message, Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    public void onDestroyView() {
        if (activeDialog != null) {
            activeDialog.dismiss();
            activeDialog = null;
        }

        binding.categoryRecyclerView.setAdapter(null);
        binding = null;

        super.onDestroyView();
    }
}