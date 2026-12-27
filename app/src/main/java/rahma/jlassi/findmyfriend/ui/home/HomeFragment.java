package rahma.jlassi.findmyfriend.ui.home;

import android.app.AlertDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

import rahma.jlassi.findmyfriend.Config;
import rahma.jlassi.findmyfriend.JSONParser;
import rahma.jlassi.findmyfriend.Position;
import rahma.jlassi.findmyfriend.PositionAdapter;
import rahma.jlassi.findmyfriend.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private ArrayList<Position> data = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Lancer automatiquement le téléchargement dès que le fragment est créé
        new Download().execute();

        return root;
    }

    class Download extends AsyncTask<Void, Void, Void> {
        AlertDialog alert;

        @Override
        protected void onPreExecute() {
            AlertDialog.Builder dialog = new AlertDialog.Builder(getActivity());
            dialog.setTitle("Loading");
            dialog.setMessage("Please wait...");
            alert = dialog.create();
            alert.show();
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try {
                JSONParser parser = new JSONParser();
                JSONObject response = parser.makeHttpRequest(Config.URL_GETALL_Position, "GET", null);

                if (response == null) {
                    Log.e("Download", "❌ Response is null — check your server URL or internet connection");
                    return null;
                }

                if (response.has("success") && response.getInt("success") == 1) {
                    data.clear();
                    JSONArray positions = response.getJSONArray("positions");

                    for (int i = 0; i < positions.length(); i++) {
                        JSONObject obj = positions.getJSONObject(i);

                        int idposition = obj.optInt("idposition", 0);
                        String pseudo = obj.optString("pseudo", "").trim();
                        String numero = obj.optString("numero", "").trim();
                        String longitude = obj.optString("longitude", "").trim();
                        String latitude = obj.optString("latitude", "").trim();

                        if (!pseudo.isEmpty() || !numero.isEmpty() || !longitude.isEmpty() || !latitude.isEmpty()) {
                            data.add(new Position(
                                    idposition,
                                    pseudo,
                                    numero,
                                    longitude,
                                    latitude
                            ));
                        }
                    }
                } else {
                    Log.e("Download", "⚠️ 'success' not found or equals 0");
                }

            } catch (Exception e) {
                Log.e("Download", "💥 Exception: " + e.getMessage());
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            alert.dismiss();

            // Mettre à jour la liste
            PositionAdapter adapter = new PositionAdapter(getActivity(), data);
            binding.lvLocation.setAdapter(adapter);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
