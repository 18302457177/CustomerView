package com.xxs.customerview.view1

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Color
import android.util.AttributeSet
import android.util.DisplayMetrics
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.HorizontalScrollView
import android.widget.RelativeLayout
import androidx.core.view.ViewCompat
import com.xxs.customerview.R

class SlidingMenu : HorizontalScrollView {
    val mMenuWidth: Int
    lateinit var mContentView: View
    lateinit var mMenuView: View
    val mGestureDetector: GestureDetector

    var mMenuIsOpen = false
    var mIsIntercept = false
    lateinit var mShadowView: View

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        val array = context.obtainStyledAttributes(attrs, R.styleable.SlidingMenu)
        val rightMargin = array.getDimension(
            R.styleable.SlidingMenu_menuRightMargin,
            dip2px(context, 50f).toFloat()
        )
        mMenuWidth = (getScreenWidth(context) - rightMargin).toInt()
        array.recycle()
        mGestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {


            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                //快速往左滑动为负数，往右滑动为正数
                if(mMenuIsOpen){
                    if(velocityX<0){
                        closeMenu()
                        return true
                    }
                }else{
                    if(velocityX>0){
                        openMenu()
                        return true
                    }
                }
                return super.onFling(e1, e2, velocityX, velocityY)
            }
        })
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        mIsIntercept = false
        if(mMenuIsOpen){
            val currentX = ev.x
            if(currentX > mMenuWidth){
                closeMenu()
                //如果返回true代表我会拦截子View的事件，但是会响应自己的onTouch事件
                mIsIntercept = true
                return true
            }
        }
        return super.onInterceptTouchEvent(ev)
    }

    override fun onFinishInflate() {
        super.onFinishInflate()
        val container: ViewGroup = getChildAt(0) as ViewGroup
        val childCount = container.childCount
        if (childCount != 2) {
            throw RuntimeException("只能放置两个子View!")
        }
        mMenuView = container.getChildAt(0)
        val menuParams = mMenuView.layoutParams
        menuParams.width = mMenuWidth
        mMenuView.layoutParams = menuParams

        mContentView = container.getChildAt(1)
        val contentParams = mContentView.layoutParams
        container.removeView(mContentView)
        val contentContainer = RelativeLayout(context)
        contentContainer.addView(mContentView)
        mShadowView = View(context)
        mShadowView.setBackgroundColor(Color.parseColor("#55000000"))
        contentContainer.addView(mShadowView)
        contentParams.width = getScreenWidth(
            context
        )
        contentContainer.layoutParams = contentParams
        container.addView(contentContainer)
        mShadowView.alpha = 0f

    }
    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)
        scrollTo(mMenuWidth, 0)
    }


    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if(mIsIntercept){
            return true
        }
        if(mGestureDetector.onTouchEvent(ev)){
            return true
        }
        if(ev.action == MotionEvent.ACTION_UP){
            val currentScrollX = scrollX
            if(currentScrollX > mMenuWidth / 2){
                closeMenu()
            }else{
                openMenu()
            }
            return true
        }
        return super.onTouchEvent(ev)
    }

    override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
        super.onScrollChanged(l, t, oldl, oldt)
        val scale = 1f*l/mMenuWidth
        val alphaScale = 1-scale
        mShadowView.alpha = alphaScale
//        val rightScale = 0.7f + 0.3f * scale
//        ViewCompat.setPivotX(mContentView,0f)
//        ViewCompat.setPivotY(mContentView,mContentView.height/2f)
//        ViewCompat.setScaleX(mContentView,rightScale)
//        ViewCompat.setScaleY(mContentView,rightScale)
//        val leftAlpha = 0.5f+ (1-scale)*0.5f
//        ViewCompat.setAlpha(mMenuView,leftAlpha)
//        val leftScale = 0.7f+(1-scale)*0.3f
//        ViewCompat.setScaleX(mMenuView,leftScale)
//        ViewCompat.setScaleY(mMenuView,leftScale)
        ViewCompat.setTranslationX(mMenuView,l*0.6f)
    }

    private fun openMenu() {
        smoothScrollTo(0,0)
        mMenuIsOpen = true
    }

    private fun closeMenu() {
        smoothScrollTo(mMenuWidth,0)
        mMenuIsOpen = false
    }

    private fun getScreenWidth(context: Context): Int {
        val wm: WindowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val outMetrics = DisplayMetrics()
        wm.defaultDisplay.getMetrics(outMetrics)
        return outMetrics.widthPixels
    }

    fun dip2px(context: Context, dpValue: Float): Int {
        val scale = context.resources.displayMetrics.density
        return (dpValue * scale + 0.5f).toInt()
    }
}