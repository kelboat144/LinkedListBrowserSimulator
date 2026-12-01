package app;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
class PageNode { String url,time; PageNode prev,next; PageNode(String u){url=u;time=LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));} }
class HistoryList {
 PageNode head,tail,current;
 void visit(String url){PageNode n=new PageNode(url);if(current==null){head=tail=current=n;return;} current.next=null;n.prev=current;current.next=n;tail=current=n;}
 boolean back(){if(current!=null&&current.prev!=null){current=current.prev;return true;}return false;}
 boolean forward(){if(current!=null&&current.next!=null){current=current.next;return true;}return false;}
 boolean remove(PageNode p){if(p==null)return false;if(p.prev!=null)p.prev.next=p.next;else head=p.next;if(p.next!=null)p.next.prev=p.prev;else tail=p.prev;if(current==p)current=p.prev!=null?p.prev:p.next;return true;}
 void clear(){head=tail=current=null;}
}
class Tab {int id;HistoryList history=new HistoryList();Tab prev,next;Tab(int i){id=i;}}
class TabManager {Tab head,current;int count=0,nextId=1;
 Tab newTab(){Tab t=new Tab(nextId++);insert(t);return t;}
 void insert(Tab t){if(head==null){head=current=t;t.next=t.prev=t;}else{Tab last=head.prev;last.next=t;t.prev=last;t.next=head;head.prev=t;current=t;}count++;}
 Tab closeCurrent(){if(current==null)return null;Tab c=current;if(c.next==c)head=current=null;else{c.prev.next=c.next;c.next.prev=c.prev;if(head==c)head=c.next;current=c.next;}c.next=c.prev=null;count--;return c;}
 void nextTab(){if(current!=null)current=current.next;}void prevTab(){if(current!=null)current=current.prev;}
}
class BookmarkNode {String url;BookmarkNode next;BookmarkNode(String u){url=u;}}
class Bookmarks {BookmarkNode head;
 boolean add(String u){BookmarkNode p=head,prev=null;while(p!=null&&p.url.compareTo(u)<0){prev=p;p=p.next;}if(p!=null&&p.url.equals(u))return false;BookmarkNode n=new BookmarkNode(u);n.next=p;if(prev==null)head=n;else prev.next=n;return true;}
 boolean remove(String u){BookmarkNode p=head,prev=null;while(p!=null&&!p.url.equals(u)){prev=p;p=p.next;}if(p==null)return false;if(prev==null)head=p.next;else prev.next=p.next;return true;}
}
class StackNode {Tab tab;StackNode next;StackNode(Tab t){tab=t;}}
class ClosedTabStack {StackNode top;void push(Tab t){StackNode n=new StackNode(t);n.next=top;top=n;}Tab pop(){if(top==null)return null;Tab t=top.tab;top=top.next;return t;}}
