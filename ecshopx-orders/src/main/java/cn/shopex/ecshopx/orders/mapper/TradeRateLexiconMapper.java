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

package cn.shopex.ecshopx.orders.mapper;

import cn.shopex.ecshopx.orders.domain.TradeRateLexicon;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TradeRateLexiconMapper extends BaseMapper<TradeRateLexicon> {

	@Select(
			"SELECT COUNT(1) FROM items WHERE company_id = #{companyId} AND goods_id = #{goodsId}")
	long countGoodsByCompany(@Param("companyId") long companyId, @Param("goodsId") long goodsId);

	@Select(
			"SELECT item_name FROM items WHERE company_id = #{companyId} AND goods_id = #{goodsId} "
					+ "ORDER BY is_default DESC, item_id ASC LIMIT 1")
	String selectGoodsName(@Param("companyId") long companyId, @Param("goodsId") long goodsId);
}
