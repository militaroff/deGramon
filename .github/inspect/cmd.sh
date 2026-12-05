J=TMessagesProj/src/main/java/org/telegram
MC=$J/messenger/MessagesController.java
MS=$J/messenger/MessagesStorage.java
NC=$J/messenger/NotificationCenter.java
CA=$J/ui/ChatActivity.java
CELL=$J/ui/Cells/ChatMessageCell.java

echo "== MC deletedMessages"
grep -n "deletedMessages" $MC | head -30
for L in $(grep -n "deletedMessages.size()" $MC | head -2 | cut -d: -f1); do
  echo "-- around $L"
  sed -n "$((L-3)),$((L+28))p" $MC | cut -c1-210
done

echo "== MS markMessagesAsDeleted"
grep -n "markMessagesAsDeleted(" $MS | head

echo "== NC events"
grep -n "messagesDeleted = totalEvents" $NC

echo "== CA register"
sed -n 2904,2914p $CA | cut -c1-150
grep -n "public void didReceivedNotification" $CA | head -3

echo "== CELL bounds"
grep -n "getBackgroundDrawableLeft\|getBackgroundDrawableRight\|getBackgroundDrawableTop\|getBackgroundDrawableBottom\|int backgroundDrawableLeft\|int backgroundDrawableRight" $CELL | head
sed -n 12719,12735p $CELL | cut -c1-170
sed -n 17343,17362p $CELL | cut -c1-170
