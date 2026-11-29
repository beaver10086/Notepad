/*
 * Copyright (C) 2007 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.android.notepad;

import android.app.ListActivity;
import android.app.LoaderManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.ContentUris;
import android.content.Context;
import android.content.CursorLoader;
import android.content.Intent;
import android.content.Loader;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.ContextMenu;
import android.view.ContextMenu.ContextMenuInfo;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;

/**
 * Displays the list of notes.
 *
 * Midterm extensions in this class:
 *   1) each list item shows the note's modification time;
 *   2) a SearchView filters by title or note content;
 *   3) notes can be filtered by category and sorted by time/title.
 */
public class NotesList extends ListActivity implements
        LoaderManager.LoaderCallbacks<Cursor>, SearchView.OnQueryTextListener {

    private static final String TAG = "NotesList";
    private static final int NOTES_LOADER = 0;
    private static final int CATEGORY_ITEM_BASE = 1000;

    /**
     * _ID, title, note, modified and category are needed by list / search / filter.
     */
    private static final String[] PROJECTION = new String[] {
            NotePad.Notes._ID,                           // 0
            NotePad.Notes.COLUMN_NAME_TITLE,             // 1
            NotePad.Notes.COLUMN_NAME_NOTE,              // 2
            NotePad.Notes.COLUMN_NAME_MODIFICATION_DATE, // 3
            NotePad.Notes.COLUMN_NAME_CATEGORY           // 4
    };

    private static final int COLUMN_INDEX_TITLE = 1;
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    private Uri mUri;
    private String[] mCategories;
    private String mSearchQuery = "";
    private String mCategoryFilter = null;
    private String mSortOrder = NotePad.Notes.DEFAULT_SORT_ORDER;
    private SimpleCursorAdapter mAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeUtils.applyTheme(this);
        super.onCreate(savedInstanceState);

        setDefaultKeyMode(DEFAULT_KEYS_SHORTCUT);

        Intent intent = getIntent();
        if (intent.getData() == null) {
            intent.setData(NotePad.Notes.CONTENT_URI);
        }
        mUri = intent.getData();
        mCategories = getResources().getStringArray(R.array.note_categories);

        // Custom content view gives us an empty-state TextView as well as the list.
        setContentView(R.layout.noteslist);
        getListView().setOnCreateContextMenuListener(this);

        String[] dataColumns = {
                NotePad.Notes.COLUMN_NAME_TITLE,
                NotePad.Notes.COLUMN_NAME_MODIFICATION_DATE,
                NotePad.Notes.COLUMN_NAME_CATEGORY
        };
        int[] viewIDs = {
                android.R.id.text1,
                R.id.note_date,
                R.id.note_category
        };

        mAdapter = new SimpleCursorAdapter(
                this, R.layout.noteslist_item, null, dataColumns, viewIDs, 0);
        mAdapter.setViewBinder(new SimpleCursorAdapter.ViewBinder() {
            @Override
            public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
                if (view.getId() == android.R.id.text1) {
                    String title = cursor.getString(columnIndex);
                    if (TextUtils.isEmpty(title)) {
                        title = getString(R.string.untitled_note);
                    }
                    ((TextView) view).setText(title);
                    return true;
                }
                if (view.getId() == R.id.note_date) {
                    int index = cursor.getColumnIndex(NotePad.Notes.COLUMN_NAME_MODIFICATION_DATE);
                    long time = index >= 0 ? cursor.getLong(index) : 0L;
                    ((TextView) view).setText(getString(R.string.timestamp_prefix) + " "
                            + DATE_FORMAT.format(new Date(time)));
                    return true;
                }
                if (view.getId() == R.id.note_category) {
                    int index = cursor.getColumnIndex(NotePad.Notes.COLUMN_NAME_CATEGORY);
                    String category = index >= 0 ? cursor.getString(index) : null;
                    if (TextUtils.isEmpty(category)) {
                        category = NotePad.Notes.DEFAULT_CATEGORY;
                    }
                    ((TextView) view).setText(category);
                    return true;
                }
                return false;
            }
        });
        setListAdapter(mAdapter);
        // Explicitly bind the empty-state TextView; ListActivity does not always
        // auto-detect it when a custom content view is used with LoaderManager.
        getListView().setEmptyView(findViewById(android.R.id.empty));

        getLoaderManager().initLoader(NOTES_LOADER, null, this);
    }

    /* --------------------------------------------------------------------- */
    /* Loader callbacks: query is rebuilt whenever search/filter/sort changes */
    /* --------------------------------------------------------------------- */

    @Override
    public Loader<Cursor> onCreateLoader(int id, Bundle args) {
        String selection = null;
        String[] selectionArgs = null;

        if (!TextUtils.isEmpty(mSearchQuery)) {
            selection = "(" + NotePad.Notes.COLUMN_NAME_TITLE + " LIKE ? OR "
                    + NotePad.Notes.COLUMN_NAME_NOTE + " LIKE ?)";
            String like = "%" + mSearchQuery + "%";
            selectionArgs = new String[] { like, like };
        }

        if (!TextUtils.isEmpty(mCategoryFilter)) {
            if (selection == null) {
                selection = NotePad.Notes.COLUMN_NAME_CATEGORY + " = ?";
                selectionArgs = new String[] { mCategoryFilter };
            } else {
                selection += " AND " + NotePad.Notes.COLUMN_NAME_CATEGORY + " = ?";
                selectionArgs = Arrays.copyOf(selectionArgs, selectionArgs.length + 1);
                selectionArgs[selectionArgs.length - 1] = mCategoryFilter;
            }
        }

        return new CursorLoader(this, mUri, PROJECTION, selection, selectionArgs, mSortOrder);
    }

    @Override
    public void onLoadFinished(Loader<Cursor> loader, Cursor data) {
        mAdapter.swapCursor(data);
    }

    @Override
    public void onLoaderReset(Loader<Cursor> loader) {
        mAdapter.swapCursor(null);
    }

    private void restartLoader() {
        getLoaderManager().restartLoader(NOTES_LOADER, null, this);
    }

    /* --------------------------------------------------------------------- */
    /* Options menu: add / search / sort / category / paste                  */
    /* --------------------------------------------------------------------- */

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.list_options_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.menu_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint(getString(R.string.search_hint));
            searchView.setOnQueryTextListener(this);
            if (!TextUtils.isEmpty(mSearchQuery)) {
                searchView.setQuery(mSearchQuery, false);
                searchItem.expandActionView();
            }
        }

        SubMenu categoryMenu = menu.findItem(R.id.menu_category).getSubMenu();
        if (categoryMenu != null) {
            for (int i = 0; i < mCategories.length; i++) {
                categoryMenu.add(Menu.NONE, CATEGORY_ITEM_BASE + i, i, mCategories[i]);
            }
        }

        Intent intent = new Intent(null, getIntent().getData());
        intent.addCategory(Intent.CATEGORY_ALTERNATIVE);
        menu.addIntentOptions(Menu.CATEGORY_ALTERNATIVE, 0, 0,
                new ComponentName(this, NotesList.class), null, intent, 0, null);

        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);

        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        MenuItem pasteItem = menu.findItem(R.id.menu_paste);
        if (pasteItem != null) {
            pasteItem.setEnabled(clipboard != null && clipboard.hasPrimaryClip());
        }

        MenuItem themeItem = menu.findItem(R.id.menu_theme);
        if (themeItem != null) {
            themeItem.setTitle(ThemeUtils.isDark(this)
                    ? R.string.theme_to_light : R.string.theme_to_dark);
        }

        final boolean haveItems = getListAdapter() != null && getListAdapter().getCount() > 0;
        if (haveItems) {
            Uri uri = ContentUris.withAppendedId(getIntent().getData(), getSelectedItemId());
            Intent[] specifics = new Intent[] { new Intent(Intent.ACTION_EDIT, uri) };
            MenuItem[] items = new MenuItem[1];
            Intent intent = new Intent(null, uri);
            intent.addCategory(Intent.CATEGORY_ALTERNATIVE);
            menu.addIntentOptions(Menu.CATEGORY_ALTERNATIVE, Menu.NONE, Menu.NONE,
                    null, specifics, intent, Menu.NONE, items);
            if (items[0] != null) {
                items[0].setShortcut('1', 'e');
            }
        } else {
            menu.removeGroup(Menu.CATEGORY_ALTERNATIVE);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_add) {
            startActivity(new Intent(Intent.ACTION_INSERT, getIntent().getData()));
            return true;
        } else if (id == R.id.menu_paste) {
            startActivity(new Intent(Intent.ACTION_PASTE, getIntent().getData()));
            return true;
        } else if (id == R.id.menu_theme) {
            ThemeUtils.setDark(this, !ThemeUtils.isDark(this));
            recreate();
            return true;
        } else if (id == R.id.menu_sort_modified_desc) {
            mSortOrder = NotePad.Notes.COLUMN_NAME_MODIFICATION_DATE + " DESC";
            restartLoader();
            return true;
        } else if (id == R.id.menu_sort_modified_asc) {
            mSortOrder = NotePad.Notes.COLUMN_NAME_MODIFICATION_DATE + " ASC";
            restartLoader();
            return true;
        } else if (id == R.id.menu_sort_title_asc) {
            mSortOrder = NotePad.Notes.COLUMN_NAME_TITLE + " COLLATE NOCASE ASC";
            restartLoader();
            return true;
        } else if (id == R.id.menu_category_all) {
            mCategoryFilter = null;
            restartLoader();
            return true;
        } else if (id >= CATEGORY_ITEM_BASE && id < CATEGORY_ITEM_BASE + mCategories.length) {
            mCategoryFilter = mCategories[id - CATEGORY_ITEM_BASE];
            restartLoader();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* --------------------------------------------------------------------- */
    /* SearchView callbacks                                                   */
    /* --------------------------------------------------------------------- */

    @Override
    public boolean onQueryTextSubmit(String query) {
        mSearchQuery = query == null ? "" : query.trim();
        restartLoader();
        return true;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        mSearchQuery = newText == null ? "" : newText.trim();
        restartLoader();
        return true;
    }

    /* --------------------------------------------------------------------- */
    /* Context menu and list clicks                                          */
    /* --------------------------------------------------------------------- */

    @Override
    public void onCreateContextMenu(ContextMenu menu, View view, ContextMenuInfo menuInfo) {
        AdapterView.AdapterContextMenuInfo info;
        try {
            info = (AdapterView.AdapterContextMenuInfo) menuInfo;
        } catch (ClassCastException e) {
            Log.e(TAG, "bad menuInfo", e);
            return;
        }

        Cursor cursor = (Cursor) getListAdapter().getItem(info.position);
        if (cursor == null) {
            return;
        }

        getMenuInflater().inflate(R.menu.list_context_menu, menu);
        menu.setHeaderTitle(cursor.getString(COLUMN_INDEX_TITLE));

        Uri uri = ContentUris.withAppendedId(getIntent().getData(), info.id);
        Intent intent = new Intent(null, uri);
        intent.addCategory(Intent.CATEGORY_ALTERNATIVE);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        menu.addIntentOptions(Menu.CATEGORY_ALTERNATIVE, 0, 0,
                new ComponentName(this, NotesList.class), null, intent, 0, null);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info;
        try {
            info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        } catch (ClassCastException e) {
            Log.e(TAG, "bad menuInfo", e);
            return false;
        }

        Uri noteUri = ContentUris.withAppendedId(getIntent().getData(), info.id);
        int id = item.getItemId();

        if (id == R.id.context_open) {
            startActivity(new Intent(Intent.ACTION_EDIT, noteUri));
            return true;
        } else if (id == R.id.context_copy) {
            ClipboardManager clipboard =
                    (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newUri(getContentResolver(), "Note", noteUri));
            }
            return true;
        } else if (id == R.id.context_delete) {
            getContentResolver().delete(noteUri, null, null);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    protected void onListItemClick(ListView l, View v, int position, long id) {
        Uri uri = ContentUris.withAppendedId(getIntent().getData(), id);
        String action = getIntent().getAction();
        if (Intent.ACTION_PICK.equals(action) || Intent.ACTION_GET_CONTENT.equals(action)) {
            setResult(RESULT_OK, new Intent().setData(uri));
        } else {
            startActivity(new Intent(Intent.ACTION_EDIT, uri));
        }
    }
}
