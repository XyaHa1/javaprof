import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class BookBox implements BookCollection{
    private BookItem head;
    private BookItem tail;
    private int size = 0;


    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(Book book) {
        Objects.requireNonNull(book, "Книга для добавления не существует");

        BookItem bookItem = new BookItem(book, null);
        if (head == null) {
            head = tail = bookItem;
        } else {
            tail.setNext(bookItem);
            tail = tail.getNext();
        }
        size++;
    }

    @Override
    public Iterator<Book> iterator() {
        return new Iterator<>() {
            private BookItem current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public Book next() {
                if (!hasNext())
                    throw new NoSuchElementException("Книги в коробке закончились");

                Book book = current.getBook();
                current = current.getNext();
                return book;
            }
        };
    }

    @Override
    public String getDescription() {
        return String.format("Коробка с %d книгами", size);
    }
}
