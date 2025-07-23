package com.example.upscmate.ui.screens.study.mindmap

import com.example.upscmate.data.model.study.mindmap.MindMapNode

import com.example.upscmate.ui.components.study.mindmap.MindMapComponents

/**
 * Utility class for operations on MindMap data structures
 */
object MindMapUtils {
    /**
     * Wrapper for MindMapComponents.MindMapUtils.flattenNodeToItems to avoid reference issues
     */
    fun flattenNodeToItems(rootNode: MindMapNode): List<com.example.upscmate.ui.components.study.mindmap.MindMapComponents.MindMapItem> {
        return MindMapComponents.MindMapUtils.flattenNodeToItems(rootNode)
    }

    /**
     * Wrapper for MindMapComponents.MindMapUtils.findNodeById to avoid reference issues
     */
    fun findNodeById(rootNode: MindMapNode, id: Long): MindMapNode? {
        return MindMapComponents.MindMapUtils.findNodeById(rootNode, id)
    }
}