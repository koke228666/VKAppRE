package com.vkontakte.android;

import android.app.AlertDialog;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieSyncManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.Stickers;
import com.vkontakte.android.fragments.BackListener;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.fragments.NewsFragment;
import com.vkontakte.android.ui.FragmentHelper;
import com.vkontakte.android.ui.NavigationDrawerDelegate;
import java.lang.reflect.Constructor;
import org.acra.ErrorReporter;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends VKActivity {
    private FrameLayout contentView;
    private boolean showNewsOnResume = false;
    private long lastUpdatedCounters = 0;
    private NavigationDrawerDelegate navDelegate = new NavigationDrawerDelegate(this, true, true);

    static {
        ConnectivityManager cm = (ConnectivityManager) VKApplication.context.getSystemService("connectivity");
        NetworkInfo info = cm.getActiveNetworkInfo();
        if (info != null && info.isAvailable()) {
            NetworkStateReceiver.isConnected = true;
            NetworkStateReceiver.updateInfo(VKApplication.context);
        }
    }

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.contentView = new FrameLayout(this);
        this.contentView.setId(R.id.fragment_wrapper);
        getWindow().setBackgroundDrawableResource(R.drawable.transparent);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        getActionBar().setHomeButtonEnabled(true);
        this.navDelegate.setContentView(this.contentView);
        SharedPreferences prefs = getApplicationContext().getSharedPreferences(null, 0);
        if (prefs.contains("sid") && prefs.contains(GiftCategoryFragment.Extra.User) && prefs.getInt(GiftCategoryFragment.Extra.User, 0) > 0) {
            ErrorReporter.getInstance().putCustomData("vk_uid", Global.uid + "");
            if (getIntent().hasExtra("class")) {
                FragmentHelper.replace(this, getIntent().getStringExtra("class"), getIntent().getBundleExtra("args"), this.navDelegate);
            } else {
                if (bundle == null) {
                    NewsFragment fragment = new NewsFragment();
                    getFragmentManager().beginTransaction().replace(R.id.fragment_wrapper, fragment, "news").commit();
                }
                setTitleMarquee();
            }
            try {
                WebView webView = new WebView(this);
                CookieSyncManager.createInstance(VKApplication.context);
                CookieSyncManager.getInstance().sync();
                webView.getSettings().setBuiltInZoomControls(false);
                webView.setWebViewClient(new WebViewClient() { // from class: com.vkontakte.android.MainActivity.1
                    @Override // android.webkit.WebViewClient
                    public boolean shouldOverrideUrlLoading(WebView view, String url) {
                        view.loadUrl(url);
                        return true;
                    }

                    @Override // android.webkit.WebViewClient
                    public void onPageFinished(WebView webView2, String url) {
                        CookieSyncManager.getInstance().sync();
                        webView2.destroy();
                    }
                });
                webView.loadUrl("https://openvk.xyz/counters.php");
            } catch (Exception e) {
            }
            setTitleMarquee();
            checkForIntro();
            return;
        }
        startActivityForResult(new Intent(this, (Class<?>) AuthActivity.class), 100);
    }

    @Override // android.app.Activity
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        this.navDelegate.onPostCreate();
    }

    @Override // android.app.Activity
    public boolean onPrepareOptionsMenu(Menu m) {
        this.navDelegate.onPrepareOptionsMenu(m);
        return super.onPrepareOptionsMenu(m);
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
        setTitleMarquee();
        this.navDelegate.onConfigurationChanged(cfg);
    }

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        if (this.showNewsOnResume) {
            this.showNewsOnResume = false;
            NewsFragment fragment = new NewsFragment();
            getFragmentManager().beginTransaction().replace(R.id.fragment_wrapper, fragment, "news").commit();
        }
        if (Global.longPoll != null && System.currentTimeMillis() - this.lastUpdatedCounters > 10000) {
            LongPollService longPollService = Global.longPoll;
            LongPollService.updateCounters();
            this.lastUpdatedCounters = System.currentTimeMillis();
        }
        NetworkStateReceiver.getNotifications(this);
    }

    private void checkForIntro() {
        int intro = getSharedPreferences(null, 0).getInt("intro", 0);
        if ((intro & 1) > 0 || (intro & 2) > 0) {
            Intent intent = new Intent(this, (Class<?>) SuggestionsActivity.class);
            if ((intro & 1) == 0) {
                intent.putExtra("groups", true);
            }
            startActivityForResult(intent, 101);
        }
    }

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (this.navDelegate.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public static void showAbout(final Context context) {
        try {
            Html.ImageGetter igetter = new Html.ImageGetter() { // from class: com.vkontakte.android.MainActivity.2
                @Override // android.text.Html.ImageGetter
                public Drawable getDrawable(String arg0) {
                    Drawable bmp = context.getResources().getDrawable(R.drawable.ic_about);
                    bmp.setBounds(0, 0, bmp.getIntrinsicWidth(), bmp.getIntrinsicHeight());
                    return bmp;
                }
            };
            AlertDialog.Builder dlg = new VKAlertDialog.Builder(context);
            if (Integer.parseInt(Build.VERSION.SDK) > 10) {
                Constructor<?> constructor = dlg.getClass().getConstructor(Context.class, Integer.TYPE);
                Object[] objArr = new Object[2];
                objArr[0] = context;
                objArr[1] = Integer.valueOf(Build.VERSION.SDK_INT >= 21 ? 4 : 2);
                dlg = (AlertDialog.Builder) constructor.newInstance(objArr);
            }
            dlg.setTitle(context.getResources().getString(R.string.menu_about));
            dlg.setMessage(Html.fromHtml("<br/><img src='1'/><br/>" + context.getResources().getString(R.string.about_text, context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName, Integer.valueOf(context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionCode)), igetter, null));
            dlg.setPositiveButton("OK", (DialogInterface.OnClickListener) null);
            if (Build.VERSION.SDK_INT < 14) {
                dlg.setIcon(android.R.drawable.ic_dialog_info);
            }
            AlertDialog d = dlg.show();
            if (Build.VERSION.SDK_INT < 21) {
                d.getWindow().setBackgroundDrawableResource(R.drawable.transparent);
            }
            ((TextView) d.findViewById(android.R.id.message)).setLinkTextColor(-6300676);
            ((TextView) d.findViewById(android.R.id.message)).setHighlightColor(-2137007108);
            ((TextView) d.findViewById(android.R.id.message)).setGravity(1);
            ((TextView) d.findViewById(android.R.id.message)).setMovementMethod(LinkMovementMethod.getInstance());
            d.findViewById(android.R.id.message).setOnTouchListener(new View.OnTouchListener() { // from class: com.vkontakte.android.MainActivity.3
                int ccnt = 0;

                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View v, MotionEvent event) {
                    this.ccnt++;
                    if (this.ccnt == 5) {
                        context.getSharedPreferences(null, 0).edit().putBoolean("sinv", true).commit();
                    }
                    return false;
                }
            });
        } catch (Exception e) {
        }
    }

    public void restartAfterLogout() {
        finish();
        Intent intent = new Intent(getApplicationContext(), (Class<?>) MainActivity.class);
        startActivity(intent);
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100) {
            if (resultCode == -1) {
                SharedPreferences prefs = getApplicationContext().getSharedPreferences(null, 0);
                NetworkStateReceiver.updateInfo(this);
                this.navDelegate.updateUserInfo();
                if (prefs.getBoolean("enableC2DM", true)) {
                    C2DM.start();
                }
                startService(new Intent(this, (Class<?>) LongPollService.class));
                this.showNewsOnResume = true;
                Friends.reload(false);
                Groups.reload(false);
                Stickers.updateInfo(null);
                if (Global.longPoll != null) {
                    LongPollService longPollService = Global.longPoll;
                    LongPollService.updateCounters();
                }
                checkForIntro();
            } else {
                finish();
            }
        }
        if (requestCode == 101 && resultCode != -1) {
            finish();
        }
    }

    @Override // android.app.Activity
    public void setTitle(CharSequence title) {
        getActionBar().setTitle(title);
        setTitleMarquee();
    }

    @Override // android.app.Activity
    public void setTitle(int res) {
        setTitle(getString(res));
    }

    private void setTitleMarquee() {
        if (this.contentView != null) {
            this.contentView.postDelayed(new Runnable() { // from class: com.vkontakte.android.MainActivity.4
                @Override // java.lang.Runnable
                public void run() {
                    int btnId;
                    try {
                        int btnId2 = Resources.getSystem().getIdentifier("action_bar_title", "id", "android");
                        if (btnId2 != 0) {
                            MainActivity.this.setTextViewMarquee((TextView) MainActivity.this.findViewById(btnId2));
                        }
                        int btnId3 = Resources.getSystem().getIdentifier("action_bar_subtitle", "id", "android");
                        if (btnId3 != 0) {
                            MainActivity.this.setTextViewMarquee((TextView) MainActivity.this.findViewById(btnId3));
                        }
                        if (Build.VERSION.SDK_INT < 17 && (btnId = Resources.getSystem().getIdentifier("action_bar", "id", "android")) != 0) {
                            ViewGroup vg = (ViewGroup) MainActivity.this.findViewById(btnId);
                            for (int i = 0; i < vg.getChildCount(); i++) {
                                if (vg.getChildAt(i) instanceof LinearLayout) {
                                    vg.getChildAt(i).setBackgroundDrawable(null);
                                    return;
                                }
                            }
                        }
                    } catch (Exception x) {
                        Log.w("vk", x);
                    }
                }
            }, 200L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setTextViewMarquee(TextView t) {
        if (t != null) {
            t.setEllipsize(TextUtils.TruncateAt.MARQUEE);
            t.setSelected(true);
            t.setHorizontalFadingEdgeEnabled(true);
            t.setFadingEdgeLength(Global.scale(10.0f));
            t.setMarqueeRepeatLimit(2);
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (!this.navDelegate.onBackPressed()) {
            ComponentCallbacks2 componentCallbacks2FindFragmentById = getFragmentManager().findFragmentById(R.id.fragment_wrapper);
            if (componentCallbacks2FindFragmentById == null || !(componentCallbacks2FindFragmentById instanceof BackListener) || !((BackListener) componentCallbacks2FindFragmentById).onBackPressed()) {
                super.onBackPressed();
            }
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onActionModeStarted(ActionMode mode) {
        super.onActionModeStarted(mode);
        ViewUtils.setStatusBarColor(getWindow(), getResources().getColor(R.color.status_bar_action_mode_bg));
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onActionModeFinished(ActionMode mode) {
        super.onActionModeFinished(mode);
        ViewUtils.setStatusBarColor(getWindow(), getResources().getColor(R.color.status_bar_bg));
    }
}
