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

package cn.shopex.ecshopx.supplier.mapper;

import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SupplierOrderMapper extends BaseMapper<SupplierOrder> {

	@Select(
			"SELECT CASE "
					+ "WHEN so.row_count > 0 AND so.positive_count = so.row_count "
					+ "AND so.min_supplier_id = so.max_supplier_id "
					+ "AND item.row_count > 0 AND item.positive_count = item.row_count "
					+ "AND item.min_supplier_id = item.max_supplier_id "
					+ "AND so.min_supplier_id = item.min_supplier_id "
					+ "THEN so.min_supplier_id ELSE NULL END "
					+ "FROM ("
					+ "SELECT COUNT(*) AS row_count, "
					+ "COUNT(CASE WHEN supplier_id > 0 THEN 1 END) AS positive_count, "
					+ "MIN(supplier_id) AS min_supplier_id, MAX(supplier_id) AS max_supplier_id "
					+ "FROM supplier_order WHERE company_id = #{companyId} AND order_id = #{orderId}"
					+ ") so CROSS JOIN ("
					+ "SELECT COUNT(*) AS row_count, "
					+ "COUNT(CASE WHEN supplier_id > 0 THEN 1 END) AS positive_count, "
					+ "MIN(supplier_id) AS min_supplier_id, MAX(supplier_id) AS max_supplier_id "
					+ "FROM orders_normal_orders_items WHERE company_id = #{companyId} AND order_id = #{orderId}"
					+ ") item")
	Long findSoleCancelSupplierId(@Param("companyId") long companyId, @Param("orderId") long orderId);
}
