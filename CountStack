final class CountStack {
    private CountNode top;
    private int size;

    void push(int value) {
        CountNode node = new CountNode(value);
        node.next = top;
        top = node;
        size++;
    }

int pop() {
        if (top == null) return 0;
        int value = top.value;
        top = top.next;
        size--;
        return value;
    }

 boolean isEmpty() {
        return top == null;
    }

 int size() {
        return size;
    }

int getAt(int index) {
        CountStack temp = new CountStack();
        for (int i = 0; i < index && !isEmpty(); i++) temp.push(pop());
        int value = pop();
        push(value);
        while (!temp.isEmpty()) push(temp.pop());
        return value;
    }

 void incrementAt(int index) {
        CountStack temp = new CountStack();
        for (int i = 0; i < index && !isEmpty(); i++) temp.push(pop());
        push(pop() + 1);
        while (!temp.isEmpty()) push(temp.pop());
    }
}
