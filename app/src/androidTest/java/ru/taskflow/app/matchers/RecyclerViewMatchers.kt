package ru.taskflow.app.matchers

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.matcher.BoundedDiagnosingMatcher
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.Matchers.equalTo

/**
 * Матчеры для RecyclerView. Проверки идут через адаптер, поэтому
 * не зависят от того, какие элементы сейчас видны на экране.
 */
object RecyclerViewMatchers {

    fun hasItemCount(expected: Int): Matcher<View> = hasItemCount(equalTo(expected))

    fun hasItemCount(countMatcher: Matcher<Int>): Matcher<View> =
        object : BoundedDiagnosingMatcher<View, RecyclerView>(RecyclerView::class.java) {

            override fun describeMoreTo(description: Description) {
                description.appendText("item count ").appendDescriptionOf(countMatcher)
            }

            override fun matchesSafely(item: RecyclerView, mismatchDescription: Description): Boolean {
                val count = item.itemCount()
                if (countMatcher.matches(count)) return true
                mismatchDescription.appendText("item count was ").appendValue(count)
                return false
            }
        }

    /** Элемент на позиции [position] удовлетворяет [itemMatcher]. */
    fun atPosition(position: Int, itemMatcher: Matcher<View>): Matcher<View> =
        object : BoundedDiagnosingMatcher<View, RecyclerView>(RecyclerView::class.java) {

            override fun describeMoreTo(description: Description) {
                description.appendText("item at position $position ").appendDescriptionOf(itemMatcher)
            }

            override fun matchesSafely(item: RecyclerView, mismatchDescription: Description): Boolean {
                val count = item.itemCount()
                if (position !in 0 until count) {
                    mismatchDescription.appendText("position $position is out of range, item count was ")
                        .appendValue(count)
                    return false
                }
                val itemView = item.bindItemView(position)
                if (itemMatcher.matches(itemView)) return true
                mismatchDescription.appendText("item at position $position: ")
                itemMatcher.describeMismatch(itemView, mismatchDescription)
                return false
            }
        }

    /** Хотя бы один элемент списка удовлетворяет [itemMatcher]. */
    fun hasItem(itemMatcher: Matcher<View>): Matcher<View> =
        object : BoundedDiagnosingMatcher<View, RecyclerView>(RecyclerView::class.java) {

            override fun describeMoreTo(description: Description) {
                description.appendText("has item ").appendDescriptionOf(itemMatcher)
            }

            override fun matchesSafely(item: RecyclerView, mismatchDescription: Description): Boolean {
                val count = item.itemCount()
                if ((0 until count).any { itemMatcher.matches(item.bindItemView(it)) }) return true
                mismatchDescription.appendText("none of ").appendValue(count).appendText(" items matched")
                return false
            }
        }

    /** Ни один элемент списка не удовлетворяет [itemMatcher]. */
    fun hasNoItem(itemMatcher: Matcher<View>): Matcher<View> =
        object : BoundedDiagnosingMatcher<View, RecyclerView>(RecyclerView::class.java) {

            override fun describeMoreTo(description: Description) {
                description.appendText("has no item ").appendDescriptionOf(itemMatcher)
            }

            override fun matchesSafely(item: RecyclerView, mismatchDescription: Description): Boolean {
                val index = (0 until item.itemCount()).firstOrNull { itemMatcher.matches(item.bindItemView(it)) }
                    ?: return true
                mismatchDescription.appendText("item at position $index matched")
                return false
            }
        }

    private fun RecyclerView.itemCount(): Int = adapter?.itemCount ?: 0

    /** Создаёт и биндит ViewHolder через адаптер - работает и для элементов за пределами экрана. */
    @Suppress("UNCHECKED_CAST")
    private fun RecyclerView.bindItemView(position: Int): View {
        val adapter = adapter as RecyclerView.Adapter<RecyclerView.ViewHolder>
        val holder = adapter.createViewHolder(this, adapter.getItemViewType(position))
        adapter.onBindViewHolder(holder, position)
        return holder.itemView
    }
}
