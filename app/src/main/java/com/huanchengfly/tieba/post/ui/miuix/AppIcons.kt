package com.huanchengfly.tieba.post.ui.miuix

import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Album1
import top.yukonga.miuix.kmp.icon.symbol.All
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Blocklist
import top.yukonga.miuix.kmp.icon.symbol.Camera1
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Clear
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Community
import top.yukonga.miuix.kmp.icon.symbol.Contacts
import top.yukonga.miuix.kmp.icon.symbol.ContactsCircle
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Create
import top.yukonga.miuix.kmp.icon.symbol.Cut
import top.yukonga.miuix.kmp.icon.symbol.Date
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.DigitalStatistics
import top.yukonga.miuix.kmp.icon.symbol.DisplayBrightness
import top.yukonga.miuix.kmp.icon.symbol.Document
import top.yukonga.miuix.kmp.icon.symbol.DoodlePen
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Error1
import top.yukonga.miuix.kmp.icon.symbol.ExpandLess
import top.yukonga.miuix.kmp.icon.symbol.ExpandMore1
import top.yukonga.miuix.kmp.icon.symbol.Favorites
import top.yukonga.miuix.kmp.icon.symbol.FavoritesFill
import top.yukonga.miuix.kmp.icon.symbol.Filter
import top.yukonga.miuix.kmp.icon.symbol.FitToScreen
import top.yukonga.miuix.kmp.icon.symbol.FullScreen
import top.yukonga.miuix.kmp.icon.symbol.GridView
import top.yukonga.miuix.kmp.icon.symbol.Help
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.HighlighterPen
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.HorizontalSplit
import top.yukonga.miuix.kmp.icon.symbol.Hotspot
import top.yukonga.miuix.kmp.icon.symbol.Image
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.JumpNext
import top.yukonga.miuix.kmp.icon.symbol.JumpPrevious
import top.yukonga.miuix.kmp.icon.symbol.LikeSelected
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.ListView
import top.yukonga.miuix.kmp.icon.symbol.Location
import top.yukonga.miuix.kmp.icon.symbol.Lock
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Notes
import top.yukonga.miuix.kmp.icon.symbol.Notifications
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.OpenWithOtherApp
import top.yukonga.miuix.kmp.icon.symbol.PageUp
import top.yukonga.miuix.kmp.icon.symbol.Paste
import top.yukonga.miuix.kmp.icon.symbol.Pause
import top.yukonga.miuix.kmp.icon.symbol.Phone
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.icon.symbol.Privacy
import top.yukonga.miuix.kmp.icon.symbol.Prohibit
import top.yukonga.miuix.kmp.icon.symbol.Recent
import top.yukonga.miuix.kmp.icon.symbol.Redo
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Reply
import top.yukonga.miuix.kmp.icon.symbol.ReplyAll
import top.yukonga.miuix.kmp.icon.symbol.Report
import top.yukonga.miuix.kmp.icon.symbol.Reset
import top.yukonga.miuix.kmp.icon.symbol.Rocket
import top.yukonga.miuix.kmp.icon.symbol.RotateLeft
import top.yukonga.miuix.kmp.icon.symbol.Save
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.SecurityStatus
import top.yukonga.miuix.kmp.icon.symbol.Send
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Share
import top.yukonga.miuix.kmp.icon.symbol.SlowMotion
import top.yukonga.miuix.kmp.icon.symbol.SmallWindow
import top.yukonga.miuix.kmp.icon.symbol.Smile
import top.yukonga.miuix.kmp.icon.symbol.Sort1
import top.yukonga.miuix.kmp.icon.symbol.Starred
import top.yukonga.miuix.kmp.icon.symbol.Tasks
import top.yukonga.miuix.kmp.icon.symbol.Theme
import top.yukonga.miuix.kmp.icon.symbol.Tune
import top.yukonga.miuix.kmp.icon.symbol.Undo
import top.yukonga.miuix.kmp.icon.symbol.Unlock
import top.yukonga.miuix.kmp.icon.symbol.UsageHelp
import top.yukonga.miuix.kmp.icon.symbol.VerticalSplit
import top.yukonga.miuix.kmp.icon.symbol.Video
import top.yukonga.miuix.kmp.icon.symbol.VolumeOff
import top.yukonga.miuix.kmp.icon.symbol.VolumeUp
import top.yukonga.miuix.kmp.icon.symbol.ZoomRing
import top.yukonga.miuix.kmp.symbol.toImageVector

/**
 * 应用侧图标门面：把 miuix 0.9.5-rc03 的 `MiuixIcons.Symbol.*`（[top.yukonga.miuix.kmp.symbol.VariableSymbol]）
 * 物化成 [ImageVector]，继续喂给只接受 `ImageVector` 的既有调用点（Icon / DropdownItem / preference 行等）。
 *
 * 0.9.5-rc03 移除了 `miuix-icons` 与 `miuix-glass-icons`，原 `MiuixIcons.Glass.*` 全部迁到
 * `MiuixIcons.Symbol.*`，且类型从 `ImageVector` 变为可变符号 `VariableSymbol`。这里统一：
 *  1. 名字映射（旧 Glass 名 → 新 Symbol 名，如 `Close` → `Close1`、`FavoriteOutline` → `Favorites`）；
 *  2. 每个图标只物化一次（`by lazy`），避免每次组合都重建 Path 节点。
 *
 * 需要可变字重（连续 wght 150..700）时直接用 `rememberSymbolPainter(MiuixIcons.Symbol.X)`，
 * 不要走这个门面。
 */
object AppIcons {
    val Add: ImageVector by lazy { MiuixIcons.Symbol.Add.toImageVector() }
    val Album: ImageVector by lazy { MiuixIcons.Symbol.Album1.toImageVector() }
    val All: ImageVector by lazy { MiuixIcons.Symbol.All.toImageVector() }
    val Back: ImageVector by lazy { MiuixIcons.Symbol.Back.toImageVector() }
    val Blocklist: ImageVector by lazy { MiuixIcons.Symbol.Blocklist.toImageVector() }
    val CameraOutline: ImageVector by lazy { MiuixIcons.Symbol.Camera1.toImageVector() }
    val ChevronBackward: ImageVector by lazy { MiuixIcons.Symbol.ChevronBackward.toImageVector() }
    val ChevronForward: ImageVector by lazy { MiuixIcons.Symbol.ChevronForward.toImageVector() }
    val Clear: ImageVector by lazy { MiuixIcons.Symbol.Clear.toImageVector() }
    val ClockOutline: ImageVector by lazy { MiuixIcons.Symbol.Recent.toImageVector() }
    val Close: ImageVector by lazy { MiuixIcons.Symbol.Close1.toImageVector() }
    val Community: ImageVector by lazy { MiuixIcons.Symbol.Community.toImageVector() }
    val Contacts: ImageVector by lazy { MiuixIcons.Symbol.Contacts.toImageVector() }
    val ContactsCircle: ImageVector by lazy { MiuixIcons.Symbol.ContactsCircle.toImageVector() }
    val Copy: ImageVector by lazy { MiuixIcons.Symbol.Copy.toImageVector() }
    val Create: ImageVector by lazy { MiuixIcons.Symbol.Create.toImageVector() }
    val Cut: ImageVector by lazy { MiuixIcons.Symbol.Cut.toImageVector() }
    val Date: ImageVector by lazy { MiuixIcons.Symbol.Date.toImageVector() }
    val Delete: ImageVector by lazy { MiuixIcons.Symbol.Delete.toImageVector() }
    val DigitalStatistics: ImageVector by lazy { MiuixIcons.Symbol.DigitalStatistics.toImageVector() }
    val DisplayBrightness: ImageVector by lazy { MiuixIcons.Symbol.DisplayBrightness.toImageVector() }
    val Document: ImageVector by lazy { MiuixIcons.Symbol.Document.toImageVector() }
    val DoodlePen: ImageVector by lazy { MiuixIcons.Symbol.DoodlePen.toImageVector() }
    val Download: ImageVector by lazy { MiuixIcons.Symbol.Download.toImageVector() }
    val Edit: ImageVector by lazy { MiuixIcons.Symbol.Edit.toImageVector() }
    val Error: ImageVector by lazy { MiuixIcons.Symbol.Error1.toImageVector() }
    val ExpandLess: ImageVector by lazy { MiuixIcons.Symbol.ExpandLess.toImageVector() }
    val ExpandMore: ImageVector by lazy { MiuixIcons.Symbol.ExpandMore1.toImageVector() }
    val FavoriteFill: ImageVector by lazy { MiuixIcons.Symbol.FavoritesFill.toImageVector() }
    val FavoriteOutline: ImageVector by lazy { MiuixIcons.Symbol.Favorites.toImageVector() }
    val Filter: ImageVector by lazy { MiuixIcons.Symbol.Filter.toImageVector() }
    val FitToScreen: ImageVector by lazy { MiuixIcons.Symbol.FitToScreen.toImageVector() }
    val FullScreen: ImageVector by lazy { MiuixIcons.Symbol.FullScreen.toImageVector() }
    val GridView: ImageVector by lazy { MiuixIcons.Symbol.GridView.toImageVector() }
    val Help: ImageVector by lazy { MiuixIcons.Symbol.Help.toImageVector() }
    val Hide: ImageVector by lazy { MiuixIcons.Symbol.Hide.toImageVector() }
    val HighlighterPen: ImageVector by lazy { MiuixIcons.Symbol.HighlighterPen.toImageVector() }
    val HomeFill: ImageVector by lazy { MiuixIcons.Symbol.HomeScreen.toImageVector() }
    val HorizontalSplit: ImageVector by lazy { MiuixIcons.Symbol.HorizontalSplit.toImageVector() }
    val Hotspot: ImageVector by lazy { MiuixIcons.Symbol.Hotspot.toImageVector() }
    val ImageOutline: ImageVector by lazy { MiuixIcons.Symbol.Image.toImageVector() }
    val Info: ImageVector by lazy { MiuixIcons.Symbol.Info.toImageVector() }
    val JumpNext: ImageVector by lazy { MiuixIcons.Symbol.JumpNext.toImageVector() }
    val JumpPrevious: ImageVector by lazy { MiuixIcons.Symbol.JumpPrevious.toImageVector() }
    val LikeSelected: ImageVector by lazy { MiuixIcons.Symbol.LikeSelected.toImageVector() }
    val Link: ImageVector by lazy { MiuixIcons.Symbol.Link.toImageVector() }
    val ListView: ImageVector by lazy { MiuixIcons.Symbol.ListView.toImageVector() }
    val Location: ImageVector by lazy { MiuixIcons.Symbol.Location.toImageVector() }
    val LockOutline: ImageVector by lazy { MiuixIcons.Symbol.Lock.toImageVector() }
    val More: ImageVector by lazy { MiuixIcons.Symbol.More.toImageVector() }
    val NotesOutline: ImageVector by lazy { MiuixIcons.Symbol.Notes.toImageVector() }
    val NotificationFill: ImageVector by lazy { MiuixIcons.Symbol.Notifications.toImageVector() }
    val Ok: ImageVector by lazy { MiuixIcons.Symbol.Ok.toImageVector() }
    val OpenWithOtherApp: ImageVector by lazy { MiuixIcons.Symbol.OpenWithOtherApp.toImageVector() }
    val PageUp: ImageVector by lazy { MiuixIcons.Symbol.PageUp.toImageVector() }
    val Paste: ImageVector by lazy { MiuixIcons.Symbol.Paste.toImageVector() }
    val Pause: ImageVector by lazy { MiuixIcons.Symbol.Pause.toImageVector() }
    val Phone: ImageVector by lazy { MiuixIcons.Symbol.Phone.toImageVector() }
    val Play: ImageVector by lazy { MiuixIcons.Symbol.Play.toImageVector() }
    val Privacy: ImageVector by lazy { MiuixIcons.Symbol.Privacy.toImageVector() }
    val Prohibit: ImageVector by lazy { MiuixIcons.Symbol.Prohibit.toImageVector() }
    val Redo: ImageVector by lazy { MiuixIcons.Symbol.Redo.toImageVector() }
    val Refresh: ImageVector by lazy { MiuixIcons.Symbol.Refresh.toImageVector() }
    val Reply: ImageVector by lazy { MiuixIcons.Symbol.Reply.toImageVector() }
    val ReplyAll: ImageVector by lazy { MiuixIcons.Symbol.ReplyAll.toImageVector() }
    val Report: ImageVector by lazy { MiuixIcons.Symbol.Report.toImageVector() }
    val Reset: ImageVector by lazy { MiuixIcons.Symbol.Reset.toImageVector() }
    val Rocket: ImageVector by lazy { MiuixIcons.Symbol.Rocket.toImageVector() }
    val RotateLeft: ImageVector by lazy { MiuixIcons.Symbol.RotateLeft.toImageVector() }
    val Save: ImageVector by lazy { MiuixIcons.Symbol.Save.toImageVector() }
    val Search: ImageVector by lazy { MiuixIcons.Symbol.Search.toImageVector() }
    val SecurityStatus: ImageVector by lazy { MiuixIcons.Symbol.SecurityStatus.toImageVector() }
    val Send: ImageVector by lazy { MiuixIcons.Symbol.Send.toImageVector() }
    val SettingsFill: ImageVector by lazy { MiuixIcons.Symbol.Settings.toImageVector() }
    val SettingsOutline: ImageVector by lazy { MiuixIcons.Symbol.Settings.toImageVector() }
    val Share: ImageVector by lazy { MiuixIcons.Symbol.Share.toImageVector() }
    val SlowMotion: ImageVector by lazy { MiuixIcons.Symbol.SlowMotion.toImageVector() }
    val SmallWindow: ImageVector by lazy { MiuixIcons.Symbol.SmallWindow.toImageVector() }
    val Smile: ImageVector by lazy { MiuixIcons.Symbol.Smile.toImageVector() }
    val Sort: ImageVector by lazy { MiuixIcons.Symbol.Sort1.toImageVector() }
    val StarFill: ImageVector by lazy { MiuixIcons.Symbol.Starred.toImageVector() }
    val Tasks: ImageVector by lazy { MiuixIcons.Symbol.Tasks.toImageVector() }
    val Theme: ImageVector by lazy { MiuixIcons.Symbol.Theme.toImageVector() }
    val Tune: ImageVector by lazy { MiuixIcons.Symbol.Tune.toImageVector() }
    val Undo: ImageVector by lazy { MiuixIcons.Symbol.Undo.toImageVector() }
    val UnlockFill: ImageVector by lazy { MiuixIcons.Symbol.Unlock.toImageVector() }
    val UsageHelp: ImageVector by lazy { MiuixIcons.Symbol.UsageHelp.toImageVector() }
    val VerticalSplit: ImageVector by lazy { MiuixIcons.Symbol.VerticalSplit.toImageVector() }
    val Video: ImageVector by lazy { MiuixIcons.Symbol.Video.toImageVector() }
    val VolumeOff: ImageVector by lazy { MiuixIcons.Symbol.VolumeOff.toImageVector() }
    val VolumeUp: ImageVector by lazy { MiuixIcons.Symbol.VolumeUp.toImageVector() }
    val ZoomRing: ImageVector by lazy { MiuixIcons.Symbol.ZoomRing.toImageVector() }
}
