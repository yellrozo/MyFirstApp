package ru.shugaev.droidquest;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {
    private boolean mIsDeceiver;  // флаг, подсмотрел ли пользователь ответ
    private static final int REQUEST_CODE_DECEIT = 0;
    private static final String TAG = "MainActivity";
    private static final String KEY_INDEX = "index";
    private static final String KEY_IS_DECEIVER = "is_deceiver";

    private Button mTrueButton;
    private Button mFalseButton;
    private Button mDeceitButton;
    private ImageButton mNextButton;
    private ImageButton mPrevButton;
    private TextView mQuestionTextView;
    private Question[] mQuestionBank;
    private int mCurrentIndex = 0;

    // Массив для хранения флагов обмана для каждого вопроса
    private boolean[] mQuestionDeceiverFlags;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate(Bundle) вызван");
        setContentView(R.layout.activity_main);

        // Инициализация массива вопросов (всего 15 вопросов)
        mQuestionBank = new Question[]{
                new Question(R.string.question_text, true),
                new Question(R.string.question_2, false),
                new Question(R.string.question_3, true),
                new Question(R.string.question_4, true),
                new Question(R.string.question_5, false),
                new Question(R.string.question_6, false),
                new Question(R.string.question_7, true),
                new Question(R.string.question_8, true),
                new Question(R.string.question_9, true),
                new Question(R.string.question_10, false),
                new Question(R.string.question_11, true),
                new Question(R.string.question_12, false),
                new Question(R.string.question_13, true),
                new Question(R.string.question_14, false),
                new Question(R.string.question_15, true)
        };

        // Инициализация массива флагов обмана для каждого вопроса
        mQuestionDeceiverFlags = new boolean[mQuestionBank.length];

        // Инициализация всех флагов значением false
        for (int i = 0; i < mQuestionDeceiverFlags.length; i++) {
            mQuestionDeceiverFlags[i] = false;
        }

        // Получаем ссылки на виджеты
        mTrueButton = findViewById(R.id.true_button);
        mFalseButton = findViewById(R.id.false_button);
        mQuestionTextView = findViewById(R.id.question_text_view);
        mNextButton = findViewById(R.id.next_button);
        mPrevButton = findViewById(R.id.prev_button);
        mDeceitButton = findViewById(R.id.deceit_button);

        // Восстановление сохранённого состояния
        if (savedInstanceState != null) {
            mCurrentIndex = savedInstanceState.getInt(KEY_INDEX, 0);
            mIsDeceiver = savedInstanceState.getBoolean(KEY_IS_DECEIVER, false);

            // Восстановление массива флагов обмана для каждого вопроса
            boolean[] savedFlags = savedInstanceState.getBooleanArray("deceiver_flags");
            if (savedFlags != null) {
                mQuestionDeceiverFlags = savedFlags;
            }

            Log.d(TAG, "Восстановлен индекс: " + mCurrentIndex +
                    ", флаг обмана: " + mIsDeceiver);
        } else {
            // При первом запуске берём флаг для текущего вопроса
            mIsDeceiver = mQuestionDeceiverFlags[mCurrentIndex];
        }

        // Установка обработчиков
        mNextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int newIndex = (mCurrentIndex + 1) % mQuestionBank.length;
                changeQuestion(newIndex);
            }
        });

        mPrevButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int newIndex = (mCurrentIndex - 1 + mQuestionBank.length) % mQuestionBank.length;
                changeQuestion(newIndex);
            }
        });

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

        mQuestionTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int newIndex = (mCurrentIndex + 1) % mQuestionBank.length;
                changeQuestion(newIndex);
            }
        });

        mDeceitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean answerIsTrue = mQuestionBank[mCurrentIndex].isAnswerTrue();
                Intent intent = DeceitActivity.newIntent(MainActivity.this, answerIsTrue);
                startActivityForResult(intent, REQUEST_CODE_DECEIT);
            }
        });

        updateQuestion();
    }

    // Новый метод для смены вопроса с сохранением флага текущего вопроса
    private void changeQuestion(int newIndex) {
        // Сохраняем текущий флаг обмана для текущего вопроса
        mQuestionDeceiverFlags[mCurrentIndex] = mIsDeceiver;

        // Переключаемся на новый вопрос
        mCurrentIndex = newIndex;

        // Загружаем флаг обмана для нового вопроса
        mIsDeceiver = mQuestionDeceiverFlags[mCurrentIndex];

        updateQuestion();
        Log.d(TAG, "Смена вопроса. Новый индекс: " + mCurrentIndex +
                ", флаг обмана: " + mIsDeceiver);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        Log.d(TAG, "onSaveInstanceState() вызван");

        // Сохраняем текущий флаг обмана для текущего вопроса
        mQuestionDeceiverFlags[mCurrentIndex] = mIsDeceiver;

        outState.putInt(KEY_INDEX, mCurrentIndex);
        outState.putBoolean(KEY_IS_DECEIVER, mIsDeceiver);
        outState.putBooleanArray("deceiver_flags", mQuestionDeceiverFlags);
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

    private void updateQuestion() {
        int question = mQuestionBank[mCurrentIndex].getTextResId();
        mQuestionTextView.setText(question);
    }

    private void checkAnswer(boolean userPressedTrue) {
        boolean answerIsTrue = mQuestionBank[mCurrentIndex].isAnswerTrue();

        int messageResId;

        // Если пользователь подсмотрел ответ для ЭТОГО вопроса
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
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK) {
            return;
        }

        if (requestCode == REQUEST_CODE_DECEIT) {
            if (data != null) {
                boolean wasShown = DeceitActivity.wasAnswerShown(data);
                if (wasShown) {
                    // Устанавливаем флаг обмана для ТЕКУЩЕГО вопроса
                    mIsDeceiver = true;
                    // Сохраняем в массиве
                    mQuestionDeceiverFlags[mCurrentIndex] = true;
                    Log.d(TAG, "Установлен флаг обмана для вопроса " + mCurrentIndex);
                }
            }
        }
    }
}