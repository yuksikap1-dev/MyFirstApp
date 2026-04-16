package ru.kapustnicova.bookdepository;

import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager.widget.ViewPager;
import java.util.List;
import android.content.Context;
import android.content.Intent;
import java.util.UUID;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentStatePagerAdapter;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class BookPagerActivity extends AppCompatActivity {
    private ViewPager mViewPager;
    private List<Book> mBooks;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_pager);

        // получаем ID книги из Intent
        UUID bookId = (UUID) getIntent().getSerializableExtra(EXTRA_BOOK_ID);

        mViewPager = findViewById(R.id.activity_book_pager_view_pager);
        mBooks = BookLab.get(this).getBooks();

        FragmentManager fragmentManager = getSupportFragmentManager();

        mViewPager.setAdapter(new FragmentStatePagerAdapter(fragmentManager) {
            @Override
            public Fragment getItem(int position) {
                Book book = mBooks.get(position);
                return BookFragment.newInstance(book.getId());
            }
            @Override
            public int getCount() {
                return mBooks.size();
            }
        });

        // находим позицию выбранной книги и устанавливаем ViewPager на неё
        for (int i = 0; i < mBooks.size(); i++) {
            if (mBooks.get(i).getId().equals(bookId)) {
                mViewPager.setCurrentItem(i);
                break;
            }
        }
    }
    private static final String EXTRA_BOOK_ID = "ru.kapustnicova.android.bookdepository.book_id";
    public static Intent newIntent(Context packageContext, UUID bookId) {
        Intent intent = new Intent(packageContext, BookPagerActivity.class);
        intent.putExtra(EXTRA_BOOK_ID, bookId);
        return intent;
    }

}

