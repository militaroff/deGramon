J=TMessagesProj/src/main/java/org/telegram
MC=$J/messenger/MessagesController.java
CA=$J/ui/ChatActivity.java
CELL=$J/ui/Cells/ChatMessageCell.java

echo "== deleteMessagesByPush usages"
grep -rn "deleteMessagesByPush" $J | cut -c1-220 | head -20

echo "== MessagesController.deleteMessagesByPush"
L=$(grep -n "void deleteMessagesByPush" $MC | head -1 | cut -d: -f1)
sed -n "${L},$((L+50))p" $MC | cut -c1-200

echo "== ChatActivity messagesDeleted"
grep -n "NotificationCenter.messagesDeleted" $CA | head
L=$(grep -n "id == NotificationCenter.messagesDeleted" $CA | head -1 | cut -d: -f1)
sed -n "${L},$((L+55))p" $CA | cut -c1-200

echo "== ChatMessageCell draw entry points"
grep -n "protected void onDraw(\|public void drawContent\|void drawMessageText\|void drawNamesLayout\|void drawBackgroundInternal\|void drawBackground(" $CELL | head -20

echo "== MessageObject deleted"
grep -n "public boolean deleted\|boolean deleted" $J/messenger/MessageObject.java | head
