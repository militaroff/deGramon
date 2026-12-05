J=TMessagesProj/src/main/java/org/telegram
CA=$J/ui/ChatActivity.java
CELL=$J/ui/Cells/ChatMessageCell.java
MO=$J/messenger/MessageObject.java
MC=$J/messenger/MessagesController.java

echo "== CELL getters"
sed -n 19077,19135p $CELL | cut -c1-160

echo "== CA chatListView decl"
grep -n "RecyclerListView chatListView\|ChatActivityListView chatListView\| chatListView;" $CA | head -5

echo "== MO getDialogId"
grep -n "public long getDialogId()" $MO | head -3

echo "== MC line 21370-21376"
sed -n 21370,21376p $MC | cut -c1-160

echo "== MC 19143-19156"
sed -n 19143,19156p $MC | cut -c1-160

echo "== ChatObject.isChannel"
grep -n "public static boolean isChannel(" $J/messenger/ChatObject.java $J/ui/Components/ChatObject.java 2>/dev/null | head
grep -rn "public static boolean isChannel(TLRPC.Chat" $J --include=ChatObject.java | head -3
