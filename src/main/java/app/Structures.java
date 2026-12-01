package app;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

class PageNode {
    String url, time;
    PageNode prev, next;
    PageNode(String url) {
        this.url = url;
        this.time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}

class HistoryList {
    PageNode head, tail, current;
    void visit(String url) {
        PageNode node = new PageNode(url);
        if (current == null) { head = tail = current = node; return; }
        current.next = null;
        tail = current;
        node.prev = current;
        current.next = node;
        tail = current = node;
    }
    boolean back() {
        if (current != null && current.prev != null) { current = current.prev; return true; }
        return false;
    }
    boolean forward() {
        if (current != null && current.next != null) { current = current.next; return true; }
        return false;
    }
    boolean remove(PageNode node) {
        if (node == null) return false;
        if (node.prev != null) node.prev.next = node.next; else head = node.next;
        if (node.next != null) node.next.prev = node.prev; else tail = node.prev;
        if (current == node) current = node.prev != null ? node.prev : node.next;
        return true;
    }
    void clear() { head = tail = current = null; }
}

class Tab {
    int id;
    HistoryList history = new HistoryList();
    Tab prev, next;
    Tab(int id) { this.id = id; }
}

class TabManager {
    Tab head, current;
    int count = 0, nextId = 1;
    Tab newTab() { Tab tab = new Tab(nextId++); insert(tab); return tab; }
    void insert(Tab tab) {
        if (head == null) {
            head = current = tab;
            tab.next = tab.prev = tab;
        } else {
            Tab last = head.prev;
            last.next = tab; tab.prev = last;
            tab.next = head; head.prev = tab;
            current = tab;
        }
        count++;
    }
    Tab closeCurrent() {
        if (current == null) return null;
        Tab closing = current;
        if (closing.next == closing) head = current = null;
        else {
            closing.prev.next = closing.next;
            closing.next.prev = closing.prev;
            if (head == closing) head = closing.next;
            current = closing.next;
        }
        closing.next = closing.prev = null;
        count--;
        return closing;
    }
    void nextTab() { if (current != null) current = current.next; }
    void prevTab() { if (current != null) current = current.prev; }
}

class BookmarkNode {
    String url;
    BookmarkNode next;
    BookmarkNode(String url) { this.url = url; }
}

class Bookmarks {
    BookmarkNode head;
    boolean add(String url) {
        BookmarkNode node = head, previous = null;
        while (node != null && node.url.compareToIgnoreCase(url) < 0) {
            previous = node; node = node.next;
        }
        if (node != null && node.url.equalsIgnoreCase(url)) return false;
        BookmarkNode added = new BookmarkNode(url);
        added.next = node;
        if (previous == null) head = added; else previous.next = added;
        return true;
    }
    boolean remove(String url) {
        BookmarkNode node = head, previous = null;
        while (node != null && !node.url.equals(url)) { previous = node; node = node.next; }
        if (node == null) return false;
        if (previous == null) head = node.next; else previous.next = node.next;
        return true;
    }
}

class StackNode {
    Tab tab;
    StackNode next;
    StackNode(Tab tab) { this.tab = tab; }
}

class ClosedTabStack {
    StackNode top;
    void push(Tab tab) { StackNode node = new StackNode(tab); node.next = top; top = node; }
    Tab pop() {
        if (top == null) return null;
        Tab tab = top.tab; top = top.next; return tab;
    }
}