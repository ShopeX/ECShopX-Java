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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺列表 data（恒 5 键 total_count int/list/tagList/defualt_address/is_recommend）。tagList=front_show=1 标签 6 键行；defualt_address 拼写原样（17 键或 {}）；is_recommend=1 仅 type 缺省无坐标无默认地址。earlyEmpty（nostores 购物车空/标签过滤空/白名单空）→ total_count=0/list=[]。
 */
@Schema(name = "DistributionShopListData")
public class DistributionShopListDataDoc {

	@Schema(description = "总条数（int）", example = "1")
	public Integer total_count;

	@Schema(description = "店铺行数组")
	@ArraySchema(schema = @Schema(implementation = DistributionShopListRowDoc.class))
	public List<Object> list;

	@Schema(description = "前台展示标签（6 键行）")
	@ArraySchema(schema = @Schema(implementation = DistributionShopListTopTagRowDoc.class))
	public List<Object> tagList;

	@Schema(description = "会员默认地址（17 键 / {}；**键名拼写 defualt_address 原样**）")
	public DistributionShopListDefaultAddressDoc defualt_address;

	@Schema(description = "推荐标记（1 无定位信息兜底 / 0 正常）", example = "0")
	public Integer is_recommend;
}
