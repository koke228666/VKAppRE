package com.vkontakte.android.photopicker.utils;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import com.vkontakte.android.photopicker.core.Dp;
import com.vkontakte.android.photopicker.view.ImageViewer;

/* JADX INFO: loaded from: classes.dex */
public class AnimUtils {
    public static final int ALPHA_ANIMATION = 2;
    public static final int NO_ANIMATION = 0;
    public static final int TRANSLATE_ANIMATION = 1;
    private static final Handler handler = new Handler(Looper.getMainLooper());

    public static void setViewVisibility(final View view, final boolean visible, final int animation) {
        handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.utils.AnimUtils.1
            @Override // java.lang.Runnable
            public void run() {
                if (!visible || view.getVisibility() != 0) {
                    if (visible || view.getVisibility() != 4) {
                        if (animation != 0) {
                            AnimatorSet animatorSet = new AnimatorSet();
                            animatorSet.setDuration(200L);
                            view.setVisibility(0);
                            if (visible) {
                                if (animation == 1) {
                                    view.setAlpha(1.0f);
                                    animatorSet.playTogether(ObjectAnimator.ofFloat(view, "translationY", view.getHeight(), 0.0f));
                                } else if (animation == 2) {
                                    view.setTranslationY(0.0f);
                                    animatorSet.playTogether(ObjectAnimator.ofFloat(view, "alpha", 0.0f, 1.0f));
                                }
                            } else if (animation == 1) {
                                view.setAlpha(1.0f);
                                animatorSet.playTogether(ObjectAnimator.ofFloat(view, "translationY", 0.0f, view.getHeight()));
                            } else if (animation == 2) {
                                view.setTranslationY(0.0f);
                                animatorSet.playTogether(ObjectAnimator.ofFloat(view, "alpha", 1.0f, 0.0f));
                            }
                            animatorSet.setInterpolator(ImageViewer.interpolator);
                            animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.photopicker.utils.AnimUtils.1.1
                                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                                public void onAnimationEnd(Animator animation2) {
                                    super.onAnimationEnd(animation2);
                                    if (!visible) {
                                        view.setVisibility(4);
                                    }
                                }

                                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                                public void onAnimationCancel(Animator animation2) {
                                    super.onAnimationCancel(animation2);
                                    onAnimationEnd(animation2);
                                }
                            });
                            animatorSet.start();
                            return;
                        }
                        view.setVisibility(visible ? 0 : 4);
                    }
                }
            }
        });
    }

    public static void shakeBadge(View badge) {
        float offset = Dp.toPx(5);
        float fullOffset = offset / 1.75f;
        float partOffset = offset / 2.5f;
        badge.animate().translationX(-partOffset).setDuration(60L).setListener(new AnonymousClass2(badge, partOffset, fullOffset));
    }

    /* JADX INFO: renamed from: com.vkontakte.android.photopicker.utils.AnimUtils$2, reason: invalid class name */
    static class AnonymousClass2 implements Animator.AnimatorListener {
        final /* synthetic */ View val$badge;
        final /* synthetic */ float val$fullOffset;
        final /* synthetic */ float val$partOffset;

        AnonymousClass2(View view, float f, float f2) {
            this.val$badge = view;
            this.val$partOffset = f;
            this.val$fullOffset = f2;
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationStart(Animator animator) {
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationCancel(Animator animator) {
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationRepeat(Animator animator) {
        }

        /* JADX INFO: renamed from: com.vkontakte.android.photopicker.utils.AnimUtils$2$1, reason: invalid class name */
        class AnonymousClass1 implements Animator.AnimatorListener {
            AnonymousClass1() {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            /* JADX INFO: renamed from: com.vkontakte.android.photopicker.utils.AnimUtils$2$1$1, reason: invalid class name and collision with other inner class name */
            class C01831 implements Animator.AnimatorListener {
                C01831() {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationRepeat(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    AnonymousClass2.this.val$badge.setTranslationX(-AnonymousClass2.this.val$fullOffset);
                    AnonymousClass2.this.val$badge.animate().translationX(AnonymousClass2.this.val$fullOffset).setDuration(50L).setListener(new Animator.AnimatorListener() { // from class: com.vkontakte.android.photopicker.utils.AnimUtils.2.1.1.1
                        @Override // android.animation.Animator.AnimatorListener
                        public void onAnimationStart(Animator animator2) {
                        }

                        @Override // android.animation.Animator.AnimatorListener
                        public void onAnimationCancel(Animator animator2) {
                        }

                        @Override // android.animation.Animator.AnimatorListener
                        public void onAnimationRepeat(Animator animator2) {
                        }

                        @Override // android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator animator2) {
                            AnonymousClass2.this.val$badge.setTranslationX(AnonymousClass2.this.val$fullOffset);
                            AnonymousClass2.this.val$badge.animate().translationX(0.0f).setDuration(60L).setListener(new Animator.AnimatorListener() { // from class: com.vkontakte.android.photopicker.utils.AnimUtils.2.1.1.1.1
                                @Override // android.animation.Animator.AnimatorListener
                                public void onAnimationStart(Animator animator3) {
                                }

                                @Override // android.animation.Animator.AnimatorListener
                                public void onAnimationCancel(Animator animator3) {
                                }

                                @Override // android.animation.Animator.AnimatorListener
                                public void onAnimationRepeat(Animator animator3) {
                                }

                                @Override // android.animation.Animator.AnimatorListener
                                public void onAnimationEnd(Animator animator3) {
                                    AnonymousClass2.this.val$badge.setTranslationX(0.0f);
                                }
                            });
                        }
                    });
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                AnonymousClass2.this.val$badge.setTranslationX(AnonymousClass2.this.val$partOffset);
                AnonymousClass2.this.val$badge.animate().translationX(-AnonymousClass2.this.val$fullOffset).setDuration(50L).setListener(new C01831());
            }
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            this.val$badge.setTranslationX(-this.val$partOffset);
            this.val$badge.animate().translationX(this.val$partOffset).setDuration(60L).setListener(new AnonymousClass1());
        }
    }
}
