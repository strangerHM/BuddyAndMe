package com.example.buddyandme;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SavedPlacesFragment extends Fragment {

    private final String[] savedPlaces = {"Home", "Office", "Mom's House", "Gym", "University"};
    private String selectedPlace;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_saved_places, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ListView listSavedPlaces = view.findViewById(R.id.listSavedPlaces);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, savedPlaces);
        listSavedPlaces.setAdapter(adapter);

        listSavedPlaces.setOnItemClickListener((parent, itemView, position, id) ->
                Toast.makeText(getContext(), "Navigating to " + savedPlaces[position], Toast.LENGTH_SHORT).show());

        registerForContextMenu(listSavedPlaces);
        listSavedPlaces.setOnItemLongClickListener((parent, itemView, position, id) -> {
            selectedPlace = savedPlaces[position];
            return false; // let the context menu open normally
        });
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        requireActivity().getMenuInflater().inflate(R.menu.menu_item_context, menu);
        menu.setHeaderTitle(selectedPlace != null ? selectedPlace : "Place");
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedPlace == null) return super.onContextItemSelected(item);
        int id = item.getItemId();
        if (id == R.id.context_edit) {
            Toast.makeText(getContext(), "Rename " + selectedPlace, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.context_delete) {
            Toast.makeText(getContext(), "Remove " + selectedPlace, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onContextItemSelected(item);
    }
}