package com.vansh.smsforwarder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class SmsReceiver extends BroadcastReceiver {

    // Yahan apna Bot-Hosting ka URL daal
    private static final String SERVER_URL = "https://8cpj6b1pf8.apps.bot-hosting.cloud/api/sms";
    
    // Yahan apna API KEY daal (jo humne app.py me daala tha)
    private static final String API_KEY = "vansh_sms_secret_99"; 

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals("android.provider.Telephony.SMS_RECEIVED")) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                try {
                    Object[] pdus = (Object[]) bundle.get("pdus");
                    String format = bundle.getString("format");
                    
                    for (Object pdu : pdus) {
                        SmsMessage smsMessage = SmsMessage.createFromPdu((byte[]) pdu, format);
                        String sender = smsMessage.getDisplayOriginatingAddress();
                        String message = smsMessage.getMessageBody();

                        // Server pe bhejne ka function call
                        sendToServer(sender, message);
                    }
                } catch (Exception e) {
                    Log.e("SMS_RECEIVER", "Error parsing SMS", e);
                }
            }
        }
    }

    private void sendToServer(final String sender, final String message) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    URL url = new URL(SERVER_URL);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                    String postData = "sender=" + URLEncoder.encode(sender, "UTF-8") +
                                      "&message=" + URLEncoder.encode(message, "UTF-8") +
                                      "&api_key=" + URLEncoder.encode(API_KEY, "UTF-8");

                    OutputStream os = conn.getOutputStream();
                    os.write(postData.getBytes());
                    os.flush();
                    os.close();

                    int responseCode = conn.getResponseCode();
                    Log.d("SMS_SENT", "Response Code: " + responseCode);

                } catch (Exception e) {
                    Log.e("SMS_SENT", "Error sending SMS", e);
                }
            }
        }).start();
    }
}
