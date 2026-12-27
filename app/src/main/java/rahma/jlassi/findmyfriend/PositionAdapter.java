package rahma.jlassi.findmyfriend;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class PositionAdapter extends BaseAdapter {

    Context context;
    ArrayList<Position> data;

    public PositionAdapter(Context context, ArrayList<Position> data) {
        this.context = context;
        this.data = data;
    }

    @Override
    public int getCount() {
        return data.size();
    }

    @Override
    public Object getItem(int position) {
        return data.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_position, parent, false);
        }

        TextView txtInfo = convertView.findViewById(R.id.txtInfo);
        Button btnCarte = convertView.findViewById(R.id.btnCarte);
        Button btnRemove = convertView.findViewById(R.id.btnRemove);

        Position p = data.get(position);

        txtInfo.setText(p.toString());

        // Ouvrir la carte
        btnCarte.setOnClickListener(v -> {
            Intent intent = new Intent(context, MapsActivity.class);
            intent.putExtra("latitude", p.latitude);
            intent.putExtra("longitude", p.longitude);
            context.startActivity(intent);
        });

        // Supprimer l'élément
        btnRemove.setOnClickListener(v -> {
            // 1️⃣ Supprimer de la base de données
            removeFromDatabase(p.idposition);

            // 2️⃣ Supprimer de la liste et mettre à jour l'affichage
            data.remove(position);
            notifyDataSetChanged();

            Toast.makeText(context, "Position supprimée ✅", Toast.LENGTH_SHORT).show();
        });

        return convertView;
    }

    private void removeFromDatabase(int id){
        try {
            SQLiteDatabase db = context.openOrCreateDatabase("MyDatabase", Context.MODE_PRIVATE, null);
            db.delete("positions", "idposition = ?", new String[]{String.valueOf(id)});
            db.close();
        } catch (Exception e){
            e.printStackTrace();
            Toast.makeText(context, "Erreur suppression en base ❌", Toast.LENGTH_SHORT).show();
        }
    }
}
