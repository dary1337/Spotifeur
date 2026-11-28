package fr.spotifeur.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.spotifeur.R
import fr.spotifeur.data.Music
import fr.spotifeur.data.MusicKind
import fr.spotifeur.ui.theme.GoogleSansRounded

/** One row of the library's All tab: the same metrics as a playlist row, whatever the kind. */
@Composable
fun LibraryOverviewItem(
    item: Music,
    pinned: Boolean,
    isLikedSongs: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val compact = LocalCompactLists.current
    val artSize = if (compact) 42.dp else 64.dp
    val artShape: Shape = if (item.kind == MusicKind.Artist) CircleShape else RoundedCornerShape(if (compact) 10.dp else 16.dp)
    val kind = when {
        isLikedSongs -> stringResource(R.string.library_kind_playlist)
        item.kind == MusicKind.Artist -> stringResource(R.string.common_artist)
        item.kind == MusicKind.Album -> stringResource(R.string.library_kind_album)
        item.kind == MusicKind.Track -> stringResource(R.string.library_kind_track)
        else -> stringResource(R.string.library_kind_playlist)
    }
    val detail = item.subtitle.takeIf { it.isNotBlank() && item.kind != MusicKind.Artist }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardDefaults.shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongPress),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(if (compact) 7.dp else 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(artSize).clip(artShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isLikedSongs -> Icon(Icons.Rounded.Favorite, null, Modifier.size(artSize / 2), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    item.imageUrl.isNullOrEmpty() && item.kind == MusicKind.Artist -> Icon(
                        painterResource(R.drawable.rounded_artist_24), null, Modifier.size(artSize / 2),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    else -> SmartImage(model = item.imageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
            }
            Spacer(Modifier.width(if (compact) 12.dp else 16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.title,
                    style = (if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium).copy(fontFamily = GoogleSansRounded),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (pinned) Icon(
                        Icons.Rounded.PushPin, stringResource(R.string.library_item_pinned),
                        Modifier.padding(end = 4.dp).size(14.dp), tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        if (detail != null) "$kind • $detail" else kind,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
