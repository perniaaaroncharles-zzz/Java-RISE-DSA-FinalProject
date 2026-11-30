final class ItemStack {
    private ItemNode top;

    void push(ItemNode item) {
        item.next = top;
        top = item;
    }

    ItemNode pop() {
       if(top==null){
       return null;
    }

    ItemNode item = top;
        top = item.next;
        item.next = null;
        return item;
    }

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

    void clear() {
        ItemNode item;
        while ((item = pop()) != null) {
            item.next = null;
        }
    }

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