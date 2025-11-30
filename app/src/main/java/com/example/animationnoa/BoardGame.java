package com.example.animationnoa;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class BoardGame extends View {

    Handler handler;
    ThreadGame threadGame;
    ArrayList<Sprite> arrayList;
    int counter = 0;
    private boolean isRun = true;
    Gun gun;
    private boolean userTouchGun = false;
    private boolean userTouchEx=false;
    ExplodingBall explodingBall;


    public BoardGame(Context context) {
        super(context);

        arrayList = new ArrayList<>();
        Bitmap bitmap = BitmapFactory.decodeResource(getResources(),R.drawable.icons8_explosion96);
        bitmap = Bitmap.createScaledBitmap(bitmap, (int)200, (int)200, true);
        Bitmap bitmap1=BitmapFactory.decodeResource(getResources(),R.drawable.icons8_gun_72);
        bitmap1=Bitmap.createScaledBitmap(bitmap1,(int) 200,(int) 200,true);
        Bitmap bitmap2=BitmapFactory.decodeResource(getResources(),R.drawable.icons8_basketball_hoop_64);
        bitmap2=Bitmap.createScaledBitmap(bitmap2,(int) 200,(int) 200,true);
        explodingBall = new ExplodingBall(200,200,bitmap);

        gun=new Gun(200,200,bitmap1,bitmap2);
        arrayList.add(explodingBall);
        arrayList.add(gun);


        Ball s1 = new Ball(100,100,50, Color.RED);
        arrayList.add(s1);
        Ball s2 = new Ball(300,100,40, Color.BLUE);
        arrayList.add(s2);


        threadGame = new ThreadGame();
        threadGame.start(); // runs as thread the run() method

        handler = new Handler(new Handler.Callback() {
            @Override
            public boolean handleMessage(@NonNull Message message) {
                counter++;
                if(counter%25 == 0)
                {
                    //Sprite s2 = new Sprite(300,100,40, Color.BLUE);

                    Ball s2 = new Ball(300,100,40, 0xFF000000+counter*10000%0x1000000);
                    arrayList.add(s2);


                }
                for (int i=0; i<arrayList.size();i++)
                {
                    arrayList.get(i).move();
                    if(i>0)
                    {
                        if(arrayList.get(i) instanceof Ball)
                        {

                            if(((Ball)arrayList.get(i)).isCollision(arrayList.get(0).getX(),arrayList.get(0).getY()))
                            {
                                arrayList.remove(i);
                            }
                        }

                    }
                }
                gun.moveBalls();

                invalidate(); // clear the canvas and calls to onDraw()
                return false;
            }
        });
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);



        Paint p = new Paint();
        canvas.drawCircle(100,100,50,p);

        for (int i=0; i<arrayList.size();i++)
        {
            arrayList.get(i).draw(canvas);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if(event.getAction() == MotionEvent.ACTION_DOWN)
        {
            isRun = false;
            userTouchGun = false;
            userTouchEx=false;
            if(gun.didUserTouchMe(event.getX(), event.getY()))
            {
                userTouchGun = true;
            }
            if ( explodingBall.didUserTouchMe(event.getX(),event.getY()))
            {
                userTouchEx=true;
            }
        }

        if(event.getAction() == MotionEvent.ACTION_MOVE)
        {
            if(userTouchEx)
                ((ExplodingBall)arrayList.get(0)).setNewLocation(event.getX(),event.getY());

            if(userTouchGun)
                ((Gun)arrayList.get(1)).setNewLocation(event.getX(),event.getY());
        }
        if (event.getAction() == MotionEvent.ACTION_UP)
            isRun = true;

        invalidate(); // clears the canvas and call to onDraw()
        return true;
    }

    private class ThreadGame extends Thread{
        @Override
        public void run() {
            super.run();
            while (true)
            {
                try {
                    sleep(40);
                    if(isRun)
                        handler.sendEmptyMessage(0);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
