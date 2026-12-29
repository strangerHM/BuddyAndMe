package com.example.buddyandme;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class SavedPlacesFragment extends Fragment {

    private DatabaseHelper databaseHelper;
    private PreferencesManager preferencesManager;

    private ArrayAdapter<String> adapter;
    private ArrayList<String> savedPlaces;

    private FirebaseSyncManager firebaseSyncManager;

    private String selectedPlace;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_saved_places,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        databaseHelper = new DatabaseHelper(requireContext());

        firebaseSyncManager =
                new FirebaseSyncManager(databaseHelper);

        firebaseSyncManager.startSync();

        preferencesManager =
                new PreferencesManager(requireContext());

        ListView listSavedPlaces =
                view.findViewById(R.id.listSavedPlaces);

        Button btnAddPlace =
                view.findViewById(R.id.btnAddPlace);

        savedPlaces = databaseHelper.getAllPlaces();

        adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                savedPlaces
        );

        listSavedPlaces.setAdapter(adapter);

        btnAddPlace.setOnClickListener(v -> showAddDialog());

        listSavedPlaces.setOnItemClickListener(
                (parent, itemView, position, id) -> {

                    String place = savedPlaces.get(position);

                    preferencesManager.saveLastPlace(place);

                    Toast.makeText(
                            requireContext(),
                            "Selected: " + place,
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );

        registerForContextMenu(listSavedPlaces);

        listSavedPlaces.setOnItemLongClickListener(
                (parent, itemView, position, id) -> {

                    selectedPlace = savedPlaces.get(position);
                    return false;
                }
        );
    }

    private void showAddDialog() {

        EditText input = new EditText(requireContext());
        input.setHint("Enter place name");

        new AlertDialog.Builder(requireContext())
                .setTitle("Add Saved Place")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {

                    String name = input.getText()
                            .toString().trim();

                    if (name.isEmpty()) {

                        Toast.makeText(
                                requireContext(),
                                "Enter a place name",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    if (databaseHelper.addPlace(name)) {

                        // Upload updated places to Firebase
                        firebaseSyncManager.uploadLocalPlaces();

                        refreshPlaces();

                    } else {

                        Toast.makeText(
                                requireContext(),
                                "Place already exists",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onCreateContextMenu(
            @NonNull ContextMenu menu,
            @NonNull View v,
            @Nullable ContextMenu.ContextMenuInfo menuInfo) {

        super.onCreateContextMenu(menu, v, menuInfo);

        requireActivity().getMenuInflater().inflate(
                R.menu.menu_item_context,
                menu
        );

        menu.setHeaderTitle(selectedPlace);
    }

    @Override
    public boolean onContextItemSelected(
            @NonNull MenuItem item) {

        if (selectedPlace == null) {
            return super.onContextItemSelected(item);
        }

        int id = item.getItemId();

        if (id == R.id.context_edit) {

            showEditDialog();
            return true;

        } else if (id == R.id.context_delete) {

            databaseHelper.deletePlace(selectedPlace);

            // Upload updated places to Firebase
            firebaseSyncManager.uploadLocalPlaces();

            refreshPlaces();

            selectedPlace = null;

            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void showEditDialog() {

        EditText input = new EditText(requireContext());
        input.setText(selectedPlace);

        String oldName = selectedPlace;

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Place")
                .setView(input)
                .setPositiveButton("Update", (dialog, which) -> {

                    String newName = input.getText()
                            .toString().trim();

                    if (!newName.isEmpty()) {

                        databaseHelper.updatePlace(
                                oldName,
                                newName
                        );

                        // Upload updated places to Firebase
                        firebaseSyncManager.uploadLocalPlaces();

                        refreshPlaces();
                    }

                    selectedPlace = null;
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshPlaces() {

        savedPlaces.clear();
        savedPlaces.addAll(databaseHelper.getAllPlaces());

        adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {

        super.onDestroyView();

        // Stop Firebase listener
        if (firebaseSyncManager != null) {
            firebaseSyncManager.stopSync();
        }

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}