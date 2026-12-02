package com.semple.manager.node;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @auther ZZW
 * @date 2023/9/13 9:59
 * @desc 森林节点归并类
 */
public class ForestNodeMerger {

	/**
	 * 将节点数组归并为一个森林（多棵树）（填充节点的children域）
	 * 时间复杂度为O(n^2)
	 *
	 * @param items 节点域
	 * @param <T>   T 泛型标记
	 * @return 多棵树的根节点集合
	 */
	public static <T extends INode> List<T> merge(List<T> items) {
		ForestNodeManager<T> forestNodeManager = new ForestNodeManager<>(items);
		items.forEach(forestNode -> {
            if (!ObjectUtil.equals(forestNode.getParentId(), 0L)) {
                INode node = forestNodeManager.getTreeNodeAT(forestNode.getParentId());
                if (node != null) {
                    node.getChildren().add(forestNode);
                } else {
                    forestNodeManager.addParentId(forestNode.getId());
                }
            }
		});
		return forestNodeManager.getRoot();
	}

    /**
     * 将tree转换为objectList
     * @param tree 树
     * @param clazz 目标类对象
     * @return
     * @param <T>       T 树泛型标记
     * @param <R>       R 结果类泛型标记
     */
    public static <T extends INode,R> List<R> treeToList(List<T> tree, Class<R> clazz){
        List<R> list = new ArrayList<>();
        tree.forEach(node->{
            R target = BeanUtil.copyProperties(node,clazz);
            list.add(target);
            if (node.getHasChildren()){
                list.addAll(Objects.requireNonNull(treeToList(node.getChildren(),clazz)));
            }
        });
        return list;
    }

    /**
     * 将节点数组归并为一个森林（多棵树）（填充节点的children域）
     * 时间复杂度为O(n^2)
     *
     * @param items 节点域
     * @param <T>   T 泛型标记
     * @return 多棵树的根节点集合
     */
    public static <T extends INodeString> List<T> mergeByString(List<T> items) {
        ForestNodeStringManager<T> forestNodeManager = new ForestNodeStringManager<>(items);
        items.forEach(forestNode -> {
            if (!ObjectUtil.equals(forestNode.getParentId(), 0L)) {
                INodeString node = forestNodeManager.getTreeNodeAT(forestNode.getParentId());
                if (node != null) {
                    node.getChildren().add(forestNode);
                } else {
                    forestNodeManager.addParentId(forestNode.getId());
                }
            }
        });
        return forestNodeManager.getRoot();
    }


}