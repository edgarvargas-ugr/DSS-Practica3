package es.ugr.dss.dssshop;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

public class LoginDialog {

    public interface OnLogin { void onLogin(); }

    public static void show(Context ctx, OnLogin callback) {
        EditText user = new EditText(ctx);
        user.setHint("Username");
        user.setSingleLine(true);

        EditText pass = new EditText(ctx);
        pass.setHint("Password");
        pass.setSingleLine(true);
        pass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        LinearLayout layout = new LinearLayout(ctx);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * ctx.getResources().getDisplayMetrics().density);
        layout.setPadding(pad, 0, pad, 0);
        layout.addView(user);
        layout.addView(pass);

        new AlertDialog.Builder(ctx)
                .setTitle("Admin authentication")
                .setMessage("Enter your Spring Boot shop credentials")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Continue", (d, w) -> {
                    String u = user.getText().toString().trim();
                    String p = pass.getText().toString();
                    if (u.isEmpty() || p.isEmpty()) {
                        Toast.makeText(ctx, "Username and password are required",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    String mensaje = pass.getText().toString();
                    if (u.isEmpty() || mensaje.isEmpty()) {
                        Toast.makeText(ctx, "Username and password are required",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    AuthSession.login(u, p);
                    callback.onLogin();
                })
                .show();
    }
}
