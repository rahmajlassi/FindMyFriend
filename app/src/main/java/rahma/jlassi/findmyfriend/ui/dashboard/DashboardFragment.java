package rahma.jlassi.findmyfriend.ui.dashboard;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import rahma.jlassi.findmyfriend.databinding.FragmentDashboardBinding;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private static final int SMS_PERMISSION_CODE = 100;
    private static final int SMS_RECEIVE_CODE = 200;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // 🔥 DEMANDER RECEIVE_SMS + READ_SMS (obligatoire pour que ton receiver fonctionne)
        askReceivePermissions();

        // 🟦 BOUTON : ENVOYER SMS
        binding.btnsendsms.setOnClickListener(view -> {

            if (ContextCompat.checkSelfPermission(
                    getActivity(), Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {

                String number = binding.edphone.getText().toString().trim();

                if (!number.isEmpty()) {

                    // 🔥 MESSAGE EXACT attendu par MysmsReceiver
                    String text = "Find Friends : Envoyer moi votre position";

                    SmsManager smsManager = SmsManager.getDefault();
                    smsManager.sendTextMessage(number, null, text, null, null);

                    Toast.makeText(getActivity(), "SMS envoyé ✅", Toast.LENGTH_SHORT).show();

                } else {
                    Toast.makeText(getActivity(), "Veuillez entrer un numéro de téléphone", Toast.LENGTH_SHORT).show();
                }

            } else {
                requestPermissions(new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
            }
        });

        return root;
    }

    // 🔥 Fonction pour demander RECEIVE_SMS + READ_SMS
    private void askReceivePermissions() {
        if (ContextCompat.checkSelfPermission(
                getActivity(), Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{
                            Manifest.permission.RECEIVE_SMS,
                            Manifest.permission.READ_SMS
                    },
                    SMS_RECEIVE_CODE
            );
        }
    }

    // Gestion permission SEND_SMS
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(getActivity(), "Permission d’envoi SMS accordée ✅", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getActivity(), "Permission d’envoi SMS refusée ❌", Toast.LENGTH_SHORT).show();
            }
        }

        if (requestCode == SMS_RECEIVE_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(getActivity(), "Permission de réception SMS accordée ✅", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getActivity(), "Votre application ne pourra pas lire les réponses ❌", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
