package com.example.ui.model

data class UserProfile(
    val id: String,
    val name: String,
    val username: String,
    val avatarUrl: String,
    val bio: String,
    val followersCount: Int,
    val followingCount: Int,
    val isVerified: Boolean = false,
    val verificationType: String = "None", // None, Creator, Celebrity, AIPatner
    val creatorEarnings: Double = 2351.40,
    val coinBalance: Int = 450,
    val isPremium: Boolean = false
)

data class VideoItem(
    val id: String,
    val creatorName: String,
    val creatorUsername: String,
    val creatorAvatarUrl: String,
    val description: String,
    val descriptionUr: String,
    val videoSimColorHex: String,
    val patternType: Int, // 1 for circle waves, 2 for diagonal bars, 3 for concentric squares
    val likes: Int,
    val comments: Int,
    val shares: Int,
    val saves: Int,
    val reposts: Int,
    val soundName: String,
    val isVerified: Boolean = false,
    val isLive: Boolean = false,
    val liveViewers: Int = 0,
    val activeFilter: String = "None",
    val EnglishCaptions: List<String> = emptyList(),
    val UrduCaptions: List<String> = emptyList()
)

data class CommentItem(
    val id: String,
    val commenterName: String,
    val commenterAvatarUrl: String,
    val textEn: String,
    val textUr: String,
    val likesCount: Int,
    val timeAgo: String
)

data class ChatItem(
    val id: String,
    val contactName: String,
    val contactAvatarUrl: String,
    val latestMessage: String,
    val latestMessageUr: String,
    val isAI: Boolean = false,
    val unreadCount: Int = 0
)

data class ChatMessage(
    val id: String,
    val senderId: String, // "me" or others
    val text: String,
    val isVoice: Boolean = false,
    val voiceDurationSec: Int = 0,
    val isImage: Boolean = false,
    val isVideo: Boolean = false,
    val assetUrl: String = "",
    val timestamp: String,
    val isModerationFailed: Boolean = false
)

data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val duration: String,
    val category: String
)

data class VirtualGift(
    val id: String,
    val name: String,
    val nameUr: String,
    val coinCost: Int,
    val iconEmoji: String,
    val particleColor: String
)

data class ModerationReport(
    val id: String,
    val type: String, // "Video", "Comment", "Chat"
    val violatorName: String,
    val contentExcerpt: String,
    val violationReason: String,
    val severity: String, // "High", "Medium", "Low"
    val timestamp: String
)
