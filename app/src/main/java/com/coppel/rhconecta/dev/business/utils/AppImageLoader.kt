package com.coppel.rhconecta.dev.business.utils

import android.content.Context
import coil.ImageLoader
import coil.decode.SvgDecoder

object AppImageLoader {

    private var instance: ImageLoader? = null

    fun get(context: Context): ImageLoader {
        if (instance == null) {
            instance = create(context)
        }
        return instance!!
    }

    fun create(context: Context): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
    }
}