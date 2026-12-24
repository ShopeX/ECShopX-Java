/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.mapper;

import cn.shopex.ecshopx.goods.domain.ItemsRelCats;
import cn.shopex.ecshopx.goods.repository.dto.SaleableCategoryPathRow;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ItemsRelCatsMapper extends BaseMapper<ItemsRelCats> {

	@Select("""
			SELECT DISTINCT rc.category_id AS categoryId, c.parent_id AS parentId, c.path AS path
			FROM goods_items_rel_cats rc
			INNER JOIN items i
			  ON i.item_id = rc.item_id
			  AND i.company_id = rc.company_id
			  AND i.distributor_id = 0
			  AND i.approve_status IN ('onsale', 'only_show')
			  AND i.audit_status = 'approved'
			  AND i.item_type = 'normal'
			  AND COALESCE(i.is_gift, 0) = 0
			LEFT JOIN items_category c
			  ON c.category_id = rc.category_id
			  AND c.company_id = rc.company_id
			WHERE rc.company_id = #{companyId}
			""")
	List<SaleableCategoryPathRow> selectHqSaleableCategoryPaths(@Param("companyId") long companyId);

	@Select("""
			SELECT DISTINCT rc.category_id AS categoryId, c.parent_id AS parentId, c.path AS path
			FROM goods_items_rel_cats rc
			INNER JOIN items i
			  ON i.item_id = rc.item_id
			  AND i.company_id = rc.company_id
			  AND i.approve_status IN ('onsale', 'only_show')
			  AND i.audit_status = 'approved'
			  AND i.item_type = 'normal'
			  AND COALESCE(i.is_gift, 0) = 0
			LEFT JOIN distribution_distributor_items d
			  ON d.distributor_id = #{distributorId}
			  AND d.item_id = rc.item_id
			  AND d.company_id = rc.company_id
			  AND d.is_can_sale = 1
			  AND d.goods_can_sale = 1
			LEFT JOIN items_category c
			  ON c.category_id = rc.category_id
			  AND c.company_id = rc.company_id
			WHERE rc.company_id = #{companyId}
			  AND (i.distributor_id = #{distributorId} OR d.id IS NOT NULL)
			""")
	List<SaleableCategoryPathRow> selectStoreSaleableCategoryPaths(
			@Param("companyId") long companyId, @Param("distributorId") long distributorId);
}
