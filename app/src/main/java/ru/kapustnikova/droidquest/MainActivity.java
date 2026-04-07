package ru.kapustnikova.droidquest;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_DECEIT = 0; // код запроса
    private static final String TAG = "QuestActivity"; // константа для логирования
    private static final String KEY_INDEX = "index"; // ключ для сохранения индекса


    private Button mTrueButton;
    private Button mFalseButton;
    private Button mNextButton;
    private Button mPrevButton;
    private TextView mQuestionTextView; // текстовое поле для вопроса
    private Button mDeceitButton; // новая кнопка

    private boolean mIsDeceiver; // флаг, подсмотрел ли пользователь ответ



    // Инициализация массива вопросов
    private Question[] mQuestionBank = new Question[] {
            new Question(R.string.question_text, true),
            new Question(R.string.question_2, false),
            new Question(R.string.question_3, true),
            new Question(R.string.question_4, true),
            new Question(R.string.question_5, false)
    };


    private int mCurrentIndex = 0; // индекс текущего вопроса


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate(Bundle) вызван");
        setContentView(R.layout.activity_main);
        // Инициализация массива вопросов

        mQuestionBank = new Question[] {
                new Question(R.string.question_text, true),
                new Question(R.string.question_2, false),
                new Question(R.string.question_3, true),
                new Question(R.string.question_4, true),
                new Question(R.string.question_5, false),

                // новые вопросы
                new Question(R.string.question_6, false),
                new Question(R.string.question_7, true),
                new Question(R.string.question_8, true),
                new Question(R.string.question_9, true),
                new Question(R.string.question_10, false)
        };

        mTrueButton = findViewById(R.id.true_button);
        mFalseButton = findViewById(R.id.false_button);
        mQuestionTextView = findViewById(R.id.question_text_view);
        mNextButton = findViewById(R.id.next_button);
        mPrevButton = findViewById(R.id.prev_button);

        // Восстановление сохраненного индекса (если есть)
        if (savedInstanceState != null) {
            mCurrentIndex = savedInstanceState.getInt(KEY_INDEX, 0);
            mIsDeceiver = savedInstanceState.getBoolean("isDeceiver", false);
            Log.d(TAG, "Восстановлен индекс: " + mCurrentIndex);
            Log.d(TAG, "Восстановлен флаг обмана: " + mIsDeceiver);
        }
        // Получение ссылки на кнопку "Обмануть!"
        mDeceitButton = findViewById(R.id.deceit_button);

        // Обработчик кнопки "Обмануть!"
        mDeceitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean answerIsTrue = mQuestionBank[mCurrentIndex].isAnswerTrue();

                Intent intent = DeceitActivity.newIntent(MainActivity.this, answerIsTrue);
                startActivityForResult(intent, REQUEST_CODE_DECEIT); // ожидаем результат
            }
        });

        // Обновлённые для кнопок "Да" и "Нет"
        mTrueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer(true);
            }
        });

        mFalseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer(false);
            }
        });

        // Слушатели для навигации (Далее/Назад)
        mNextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentIndex = (mCurrentIndex + 1) % mQuestionBank.length;
                mIsDeceiver = false;
                updateQuestion();
            }
        });

        mPrevButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentIndex = (mCurrentIndex - 1 + mQuestionBank.length) % mQuestionBank.length;
                mIsDeceiver = false;
                updateQuestion();
            }
        });

        mQuestionTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentIndex = (mCurrentIndex + 1) % mQuestionBank.length;
                mIsDeceiver = false;
                updateQuestion();
            }
        });

        updateQuestion();
    }

    // Метод для обновления текста вопроса на экране
    private void updateQuestion() {
        int question = mQuestionBank[mCurrentIndex].getTextResId();
        mQuestionTextView.setText(question);
    }

    // Новый метод для проверки ответа пользователя
    private void checkAnswer(boolean userPressedTrue) {
        boolean answerIsTrue = mQuestionBank[mCurrentIndex].isAnswerTrue();
        int messageResId;

        // Если пользователь подсмотрел ответ
        if (mIsDeceiver) {
            messageResId = R.string.judgment_toast;
        } else {
            // Обычная проверка ответа
            if (userPressedTrue == answerIsTrue) {
                messageResId = R.string.correct_toast;
            } else {
                messageResId = R.string.incorrect_toast;
            }
        }

        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() вызван");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() вызван");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() вызван");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() вызван");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() вызван");
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        Log.d(TAG, "onSaveInstanceState() вызван");
        outState.putInt(KEY_INDEX, mCurrentIndex);
        outState.putBoolean("isDeceiver", mIsDeceiver);

    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Проверяем, что результат успешный
        if (resultCode != RESULT_OK) {
            return;
        }
        // Проверяем код запроса
        if (requestCode == REQUEST_CODE_DECEIT) {
            if (data != null) {
                mIsDeceiver = DeceitActivity.wasAnswerShown(data);
                Log.d(TAG, "Обман зафиксирован: " + mIsDeceiver); // опционально для логирования
            }
        }
    }
}