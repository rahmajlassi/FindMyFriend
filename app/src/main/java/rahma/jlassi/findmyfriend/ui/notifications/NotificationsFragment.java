package rahma.jlassi.findmyfriend.ui.notifications;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import java.util.HashMap;
import rahma.jlassi.findmyfriend.Config;
import rahma.jlassi.findmyfriend.JSONParser;
import rahma.jlassi.findmyfriend.databinding.FragmentNotificationsBinding;


public class NotificationsFragment extends Fragment {

    private FragmentNotificationsBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentNotificationsBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        binding.btnAddLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pseudo = binding.editPseudo.getText().toString();
                String numero = binding.editNumero.getText().toString();
                String latitude = binding.editLatitude.getText().toString();
                String longitude = binding.editLongitude.getText().toString();





                new AddLocationTask(pseudo, numero, latitude, longitude).execute();
            }
        });

        return root;
    }

    class AddLocationTask extends AsyncTask<Void, Void, Boolean> {
        String pseudo, numero, latitude, longitude;

        AddLocationTask(String pseudo, String numero, String latitude, String longitude) {
            this.pseudo = pseudo;
            this.numero = numero;
            this.latitude = latitude;
            this.longitude = longitude;
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            JSONParser jParser = new JSONParser();
            HashMap<String,String> params = new HashMap<>();
            params.put("pseudo", pseudo);
            params.put("numero", numero);
            params.put("latitude", latitude);
            params.put("longitude", longitude);

            jParser.makeHttpRequest(Config.URL_ADD_Position, "POST", params);
            return true;
        }

        @Override
        protected void onPostExecute(Boolean success) {
            Toast.makeText(getActivity(), "Location added successfully", Toast.LENGTH_SHORT).show();
            // Optional: clear fields
            binding.editPseudo.setText("");
            binding.editNumero.setText("");
            binding.editLatitude.setText("");
            binding.editLongitude.setText("");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
