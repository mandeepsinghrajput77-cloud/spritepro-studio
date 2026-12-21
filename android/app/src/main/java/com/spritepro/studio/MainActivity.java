package com.spritepro.studio;

import android.os.Bundle;
import android.view.Gravity;
import android.webkit.JavascriptInterface;
import android.widget.FrameLayout;
import com.getcapacitor.BridgeActivity;
import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;
import com.unity3d.ads.UnityAdsShowOptions;
import com.unity3d.services.banners.BannerView;
import com.unity3d.services.banners.UnityBannerSize;

public class MainActivity extends BridgeActivity {
    private final String GAME_ID = "800548417"; 
    private final String BANNER_ID = "Banner_Android";
    private final String INTERSTITIAL_ID = "Interstitial_Android";
    private final boolean TEST_MODE = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        UnityAds.initialize(getApplicationContext(), GAME_ID, TEST_MODE, new IUnityAdsInitializationListener() {
            @Override
            public void onInitializationComplete() {
                runOnUiThread(() -> {
                    loadBottomBanner();
                    UnityAds.load(INTERSTITIAL_ID, new IUnityAdsLoadListener() {
                        @Override public void onUnityAdsAdLoaded(String placementId) {}
                        @Override public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {}
                    });
                });
            }
            @Override
            public void onInitializationFailed(UnityAds.UnityAdsInitializationError error, String message) {}
        });

        this.bridge.getWebView().addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void showInterstitial() {
                runOnUiThread(() -> {
                    UnityAds.show(MainActivity.this, INTERSTITIAL_ID, new UnityAdsShowOptions(), new IUnityAdsShowListener() {
                        @Override public void onUnityAdsShowComplete(String placementId, UnityAds.UnityAdsShowCompletionState state) {
                            UnityAds.load(INTERSTITIAL_ID, new IUnityAdsLoadListener() {
                                @Override public void onUnityAdsAdLoaded(String id) {}
                                @Override public void onUnityAdsFailedToLoad(String id, UnityAds.UnityAdsLoadError err, String msg) {}
                            });
                        }
                        @Override public void onUnityAdsShowFailure(String placementId, UnityAds.UnityAdsShowError error, String message) {}
                        @Override public void onUnityAdsShowStart(String placementId) {}
                        @Override public void onUnityAdsShowClick(String placementId) {}
                    });
                });
            }
        }, "AndroidAds");
    }

    private void loadBottomBanner() {
        BannerView bannerView = new BannerView(this, BANNER_ID, new UnityBannerSize(320, 50));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        addContentView(bannerView, params);
        bannerView.load();
    }
}
