package com.github.ayastrebov.telegram.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** This object describes a TON wallet card, which is shown on the profile page of a user to everyone. */
@Serializable
public data class TonWalletCard(
    /** Address of the wallet. */
    val address: String,

    /** Balance of the wallet, in the smallest units of the cryptocurrency, as a decimal number. */
    val amount: String,

    /** Stickers placed on the card. */
    val stickers: List<TonWalletCardSticker>,

    /** Address of the NFT of one of the stickers, whose colors must be used for the card background; omitted if the default background must be used. */
    @SerialName("background_nft_address")
    val backgroundNftAddress: String? = null,
)

/** This object describes a sticker on a TON wallet card. */
@Serializable
public data class TonWalletCardSticker(
    /** Position of the sticker on the card. */
    val position: AreaPosition,

    /** The NFT shown as the sticker. */
    val nft: TonNft,
)

/** This object represents an NFT in the TON blockchain. */
@Serializable
public data class TonNft(
    /** Address of the NFT. */
    val address: String,

    /** Index of the NFT among all NFTs from the collection as a decimal number. */
    val index: String,

    /** Name of the NFT. */
    val name: String,

    /** Description of the NFT. */
    val description: String,

    /** Address of the collection to which the NFT belongs; omitted if unknown. */
    @SerialName("collection_address")
    val collectionAddress: String? = null,

    /** Attributes of the NFT. */
    val attributes: List<TonNftAttribute>? = null,

    /** The unique gift corresponding to the NFT. */
    val gift: UniqueGift? = null,
)

/** This object represents an attribute of an NFT in the TON blockchain. */
@Serializable
public data class TonNftAttribute(
    /** Trait type of the attribute. */
    @SerialName("trait_type")
    val traitType: String,

    /** Value of the attribute. */
    val value: String,
)

/** Describes a service message about a transfer with a TON wallet. */
@Serializable
public data class TonWalletTransfer(
    /** Unique identifier of the transaction; may be empty if the transfer hasn't been sent yet. */
    @SerialName("transaction_id")
    val transactionId: String,

    /** Address of the transfer peer in the TON blockchain. */
    @SerialName("peer_address")
    val peerAddress: String,

    /** The amount of transferred cryptocurrency, in the smallest units of the cryptocurrency, as a decimal number; negative for outgoing transfers. */
    val amount: String,

    /** Comment added to the transfer; omitted if the comment is encrypted. */
    val comment: String? = null,
)

/** Describes the position of a rectangle area on a story media or a TON wallet card. */
@Serializable
public data class AreaPosition(
    /** The abscissa of the area's center, as a percentage of the media or the card width. */
    @SerialName("x_percentage")
    val xPercentage: Double,

    /** The ordinate of the area's center, as a percentage of the media or the card height. */
    @SerialName("y_percentage")
    val yPercentage: Double,

    /** The width of the area's rectangle, as a percentage of the media or the card width. */
    @SerialName("width_percentage")
    val widthPercentage: Double,

    /** The height of the area's rectangle, as a percentage of the media or the card height. */
    @SerialName("height_percentage")
    val heightPercentage: Double,

    /** The clockwise rotation angle of the rectangle, in degrees; 0-360. */
    @SerialName("rotation_angle")
    val rotationAngle: Double,

    /** The radius of the rectangle corner rounding, as a percentage of the media or the card width. */
    @SerialName("corner_radius_percentage")
    val cornerRadiusPercentage: Double,
)
