package com.example.buddyandme;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ModulesFragment extends Fragment {

    private static final String ARG_NAME = "USER_NAME";
    private static final String ARG_EMAIL = "USER_EMAIL";

    private String userName, userEmail;
    private DashboardModule selectedModule;

    public static ModulesFragment newInstance(String userName, String userEmail) {
        ModulesFragment fragment = new ModulesFragment();
        Bundle args = new Bundle();
        args.putString(ARG_NAME, userName);
        args.putString(ARG_EMAIL, userEmail);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userName = getArguments().getString(ARG_NAME);
            userEmail = getArguments().getString(ARG_EMAIL);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_modules, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerDashboard = view.findViewById(R.id.recyclerDashboard);
        recyclerDashboard.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerDashboard.setAdapter(new DashboardAdapter(getDashboardModules(), new DashboardAdapter.OnModuleClickListener() {
            @Override
            public void onModuleClick(DashboardModule module, View anchorView) {

                String moduleName = module.getTitle();

                // PROFILE
                if (moduleName.equals(getString(R.string.module_profile))) {

                    Intent intent = new Intent(getActivity(), ProfileActivity.class);
                    intent.putExtra("USER_NAME", userName);
                    intent.putExtra("USER_EMAIL", userEmail);
                    startActivity(intent);

                } else if (module.getTitle().equals("Search")) {

                    Intent intent = new Intent(getContext(), MapActivity.class);
                    intent.putExtra("MAP_MODE", "FIND_LOCATION");
                    startActivity(intent);

                } else if (module.getTitle().equals("Find Location")) {

                    Intent intent = new Intent(getContext(), MapActivity.class);
                    intent.putExtra("MAP_MODE", "CURRENT_LOCATION");
                    startActivity(intent);

                } else if (module.getTitle().equals("Map View")) {

                    Intent intent = new Intent(getContext(), MapActivity.class);
                    intent.putExtra("MAP_MODE", "MAP_VIEW");
                    startActivity(intent);

                } else {

                    Toast.makeText(getContext(),
                            module.getTitle() + " clicked",
                            Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onModuleLongClick(DashboardModule module, int position, View itemView) {
                selectedModule = module;
                registerForContextMenu(itemView);
                getActivity().openContextMenu(itemView);
                unregisterForContextMenu(itemView);
            }

            @Override
            public void onModulePopupAction(DashboardModule module, int itemId) {
                if (itemId == R.id.popup_pin) {
                    Toast.makeText(getContext(), module.getTitle() + " pinned to top", Toast.LENGTH_SHORT).show();
                } else if (itemId == R.id.popup_share) {
                    Toast.makeText(getContext(), "Sharing " + module.getTitle(), Toast.LENGTH_SHORT).show();
                }
            }
        }));
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        requireActivity().getMenuInflater().inflate(R.menu.menu_item_context, menu);
        menu.setHeaderTitle(selectedModule != null ? selectedModule.getTitle() : "Module");
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedModule == null) return super.onContextItemSelected(item);
        int id = item.getItemId();
        if (id == R.id.context_edit) {
            Toast.makeText(getContext(), "Edit " + selectedModule.getTitle(), Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.context_delete) {
            Toast.makeText(getContext(), "Delete " + selectedModule.getTitle(), Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showModuleToast(String moduleName) {
        Toast.makeText(getContext(), getString(R.string.module_clicked, moduleName), Toast.LENGTH_SHORT).show();
    }

    private List<DashboardModule> getDashboardModules() {
        List<DashboardModule> modules = new ArrayList<>();
        modules.add(new DashboardModule(getString(R.string.module_find_location), android.R.drawable.ic_menu_mylocation));
        modules.add(new DashboardModule(getString(R.string.module_saved_places), android.R.drawable.ic_menu_myplaces));
        modules.add(new DashboardModule(getString(R.string.module_map_view), android.R.drawable.ic_menu_mapmode));
        modules.add(new DashboardModule(getString(R.string.module_search), android.R.drawable.ic_menu_search));
        modules.add(new DashboardModule(getString(R.string.module_settings), android.R.drawable.ic_menu_preferences));
        modules.add(new DashboardModule(getString(R.string.module_profile), android.R.drawable.ic_menu_info_details));
        return modules;
    }
}