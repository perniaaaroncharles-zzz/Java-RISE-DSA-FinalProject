// This keeps item records together for easy adding and removing.
final class ItemStack {
    private ItemNode top;

    void push(ItemNode item) {
        item.next = top;
        top = item;
    }

    // Removes and returns the newest item.
    ItemNode pop() {
       if(top==null){
       return null;
    }

    ItemNode item = top;
        top = item.next;
        item.next = null;
        return item;
    }

    // Counts the items while keeping the list unchanged.
    int size() {
        ItemStack temp = new ItemStack();
        int count = 0;
        ItemNode item;
        while ((item = pop()) != null) {
            count++;
            temp.push(item);
        }
        while ((item = temp.pop()) != null) push(item);
        return count;
    }

    // Removes every item from the list.
    void clear() {
        ItemNode item;
        while ((item = pop()) != null) {
            item.next = null;
        }
    }

    // Checks whether an item ID appears in the list.
    boolean contains(String id) {
        ItemStack temp = new ItemStack();
        ItemNode found;
        boolean contains = false;
        while ((found = pop()) != null) {
            if (found.id.equals(id)) {
                contains = true;
            }
            temp.push(found);
        }
     while ((found = temp.pop()) != null) {
            push(found);
        }
        return contains;
    }
}
