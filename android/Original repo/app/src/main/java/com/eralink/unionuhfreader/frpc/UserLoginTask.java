package com.eralink.unionuhfreader.frpc;

import android.os.AsyncTask;
import android.util.Log;

import frpclib.Frpclib;

public class UserLoginTask extends AsyncTask<Void, Void, Boolean> {
    private final String mConfigPath;
   public   UserLoginTask(String email) {
        mConfigPath = email;
    }

    @Override
    protected void onPreExecute() {

        super.onPreExecute();
    }

    @Override
    protected Boolean doInBackground(Void... params) {
        try {
            Frpclib.run(mConfigPath);
        } catch (Throwable e) {
            if (e != null && e.getMessage() != null) {
                Log.e("throwable", e.getMessage() + "");
            }

        }
        return true;
    }

    @Override
    protected void onPostExecute(final Boolean success) {
        //由于Frpclib.run(mConfigPath)该方法保持了长连接，所以这些方法都走不进去，只是摆设
        if (success) {
        } else {
        }
       // mAuthTask = null;
//            finish();
    }

    @Override
    protected void onCancelled() {
        //由于Frpclib.run(mConfigPath)该方法保持了长连接，所以这些方法都走不进去，只是摆设，但退出程序会走这个方法
        Log.e("onCancelled", "+++++++");
      //  mAuthTask = null;
    }
}
