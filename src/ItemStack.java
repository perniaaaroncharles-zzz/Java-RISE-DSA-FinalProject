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