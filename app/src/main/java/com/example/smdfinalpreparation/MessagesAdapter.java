package com.example.smdfinalpreparation;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;

// Binds a query to RecyclerView that responds to real-time events.
public class MessagesAdapter extends FirebaseRecyclerAdapter<Message, MessagesAdapter.MessageViewHolder>
{
    Context c;

    // This is different. In the normal, we used to pass the array manually, but here we pass the query.
    public MessagesAdapter(@NonNull FirebaseRecyclerOptions<Message> options, Context c) {
        super(options);
        this.c = c;
    }

    @Override
    protected void onBindViewHolder(@NonNull MessageViewHolder holder, int position, @NonNull Message model) {
        holder.tvText.setText(model.getText());
        // This is it for now.
    }

    @Override
    public int getItemViewType(int position) {
        Message msg = getItem(position);

        if ("user".equals(msg.getRole())) return 0;
        return 1;
    }

    // This is the same as normal.
    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // IF VIEW TYPE is 0, it is UserMessage, else it is AiMessage;
        View v = null;
        if (viewType == 0){
            v = LayoutInflater.from(c).inflate(R.layout.single_user_message, parent, false);
        }
        else {
            v = LayoutInflater.from(c).inflate(R.layout.single_ai_message, parent, false);
        }
        return new MessageViewHolder(v);
    }

    // This is also the same as normal.
    public class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvText;
        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.tvText);
        }
    }
}
