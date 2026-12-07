// This keeps a list of numbers for chart totals.
final class CountStack {
    private CountNode top;
    private int size;

    void push(int value) {
        CountNode node = new CountNode(value);
        node.next = top;
        top = node;
        size++;
    }

    // Removes and returns the newest number.
int pop() {
        if (top == null) return 0;
        int value = top.value;
        top = top.next;
        size--;
        return value;
    }

    // Checks whether no numbers remain.
 boolean isEmpty() {
        return top == null;
    }

    // Reports how many numbers are stored.
 int size() {
        return size;
    }

    // Finds a number at a chosen position.
int getAt(int index) {
        CountStack temp = new CountStack();
        for (int i = 0; i < index && !isEmpty(); i++) temp.push(pop());
        int value = pop();
        push(value);
        while (!temp.isEmpty()) push(temp.pop());
        return value;
    }

    // Raises the number at a chosen position by one.
 void incrementAt(int index) {
        CountStack temp = new CountStack();
        for (int i = 0; i < index && !isEmpty(); i++) temp.push(pop());
        push(pop() + 1);
        while (!temp.isEmpty()) push(temp.pop());
    }
}
