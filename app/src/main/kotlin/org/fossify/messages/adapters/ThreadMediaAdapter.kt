package org.fossify.messages.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.request.RequestOptions
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.messages.databinding.ItemThreadMediaBinding
import org.fossify.messages.models.ThreadMediaItem

class ThreadMediaAdapter(
    private val items: List<ThreadMediaItem>,
    private val onItemClick: (ThreadMediaItem) -> Unit
) : RecyclerView.Adapter<ThreadMediaAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemThreadMediaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemThreadMediaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.threadMediaPlay.beVisibleIf(item.isVideo)
        Glide.with(holder.binding.threadMediaImage)
            .load(item.attachment.getUri())
            .apply(
                RequestOptions()
                    .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                    .transform(CenterCrop())
            )
            .into(holder.binding.threadMediaImage)

        holder.binding.root.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        Glide.with(holder.binding.threadMediaImage).clear(holder.binding.threadMediaImage)
    }

    override fun getItemCount() = items.size
}
