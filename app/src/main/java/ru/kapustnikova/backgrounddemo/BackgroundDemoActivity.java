package ru.kapustnikova.backgrounddemo;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.os.AsyncTask;

import java.io.IOException;

public class BackgroundDemoActivity extends AppCompatActivity {
    // Таймер
    private TextView mTimerText;
    private Button mStartTimerButton;
    private Button mStopTimerButton;
    private Handler mHandler = new Handler();
    private int mSeconds = 0;
    private boolean mTimerRunning = false;

    // Фоновая загрузка
    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mResultText;
    private Button mStartLoadingButton;
    private LoadingTask mLoadingTask;
    private Button mCancelLoadingButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);
        initTimerUI();
        initLoadingUI();
    }

    private void initTimerUI() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);
        mStartTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimer();
            }
        });
        mStopTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTimer();
            }
        });
    }

    private void startTimer() {
        mTimerRunning = true;
        mSeconds = 0;
        mStartTimerButton.setEnabled(false);
        mStopTimerButton.setEnabled(true);
        // Запускаем обновление таймера
        runTimer();
    }

    private void runTimer() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                if (mTimerRunning) {
                    mSeconds++;
                    mTimerText.setText(mSeconds + " секунд");
                    // Запускаем снова через 1 секунду
                    mHandler.postDelayed(this, 1000);
                }
            }
        });
    }

    private void stopTimer() {
        mTimerRunning = false;
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
    }

    private void initLoadingUI() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);
        mCancelLoadingButton = findViewById(R.id.cancel_loading_button);
        mStartLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startLoading();
            }

        });
        mCancelLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mLoadingTask != null) {
                    mLoadingTask.cancel(true);  // Прерываем AsyncTask
                }
                mCancelLoadingButton.setEnabled(false);
                mStartLoadingButton.setEnabled(true);
                mResultText.setText("Загрузка отменена пользователем");
            }
        });
        Button goToNotificationsButton = findViewById(R.id.go_to_notifications_button);
        goToNotificationsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BackgroundDemoActivity.this, NotificationDemoActivity.class);
                startActivity(intent);
            }
        });
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mResultText.setText("");
        mProgressBar.setProgress(0);
        mProgressText.setText("Прогресс: 0%");
        mLoadingTask = new LoadingTask();
        mLoadingTask.execute(100); // Эмулируем загрузку 100 единиц
        mCancelLoadingButton.setEnabled(true);
    }

    // AsyncTask: <Params, Progress, Result>
    private class LoadingTask extends AsyncTask<Integer, Integer, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mResultText.setText("Начинаем загрузку...");
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];
            try {
                for (int i = 1; i <= max; i++) {
                    Thread.sleep(100);

                    // случайная ошибка
                    if (i == 30 && Math.random() < 0.5) {
                        throw new IOException("Сбой сети: потеря соединения");
                    }

                    publishProgress(i, max);
                }
            } catch (InterruptedException e) {
                return "Загрузка прервана";
            } catch (IOException e) {
                return e.getMessage();
            }
            return "Загрузка завершена! Загружено " + max + " элементов";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null && result.contains("ошибка") || result != null && result.contains("Сбой")) {
                mResultText.setText(result);
                mResultText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                mResultText.setText(result);
                mResultText.setTextColor(getResources().getColor(android.R.color.black));
            }
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
        }

        @Override
        protected void onCancelled(String result) {
            mResultText.setText(result != null ? result : "Загрузка отменена");
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Останавливаем таймер и отменяем задачу
        mTimerRunning = false;
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
        }
    }
}

