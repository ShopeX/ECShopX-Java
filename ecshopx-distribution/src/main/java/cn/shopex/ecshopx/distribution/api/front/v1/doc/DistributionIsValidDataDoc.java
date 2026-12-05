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
 * 仅 OpenAPI 文档；is_valid data（**多分支多态**，与 DistributionIsValidRawRow allOf 合并表达）：① 兜底最小 3 键 {distributor_id:0,is_delivery:true,is_ziti:false}；② 简单 fallback=原始行（未格式化）；③ 格式化行=原始 72 列（覆写后）+ store_address/store_name/phone/selfDeliveryRule；④ 指定 id 分支追加 status（is_valid=true → **false**，语义反转）/old_valid=true/phone=mobile 原样/store_address=address/store_name=name；⑤ is_valid=true 尾字段 status=false/old_valid=false/phone=解密 mobile/store_address=address/store_name=name + show_score→scoreList + show_marketing_activity→marketingActivityList + show_sales_count→sales_count；⑥ 最近店分支追加 distance（公里 BigDecimal）；nostores 无近店回退 default 行 + real_default=1；whitelist(show_type=self) 无命中 → **{} 空对象**。
 */
@Schema(name = "DistributionIsValidData")
public class DistributionIsValidDataDoc {

	@Schema(description = "完整地址（格式化拼接；直辖市省略市；尾字段分支=address 原样）")
	public String store_address;

	@Schema(description = "店铺名（=name）")
	public String store_name;

	@Schema(description = "电话（格式化分支=mobile 原样；尾字段分支=解密明文）")
	public String phone;

	@Schema(description = "自配送配置（Redis，缺省 4 键模板）")
	public DistributionFrontStoreRowDoc.DistributionSelfDeliveryRuleDoc selfDeliveryRule;

	@Schema(description = "状态（指定 id 分支 is_valid=true → false；尾字段恒 false）")
	public Boolean status;

	@Schema(description = "旧有效标记（指定 id 分支 true；尾字段 false）")
	public Boolean old_valid;

	@Schema(description = "距离（公里；仅最近店 SQL 分支）", example = "1.25")
	public java.math.BigDecimal distance;

	@Schema(description = "回退标记（仅 nostores/whitelist 近店回退 default 时 =1）", example = "1")
	public Integer real_default;

	@Schema(description = "评分（仅 show_score 非空）")
	public DistributionIsValidScoreDoc scoreList;

	@Schema(description = "进行中活动数组（仅 show_marketing_activity 非空；13 列行）")
	@ArraySchema(schema = @Schema(implementation = DistributionIsValidMarketingRowDoc.class))
	public List<Object> marketingActivityList;

	@Schema(description = "销量（仅 show_sales_count 非空；缺省 0）", example = "120")
	public Long sales_count;

	@Schema(description = "白名单隐藏标记（getDistributorSelf open_divided=0 回退 default 时 =1）", example = "1")
	public Integer white_hidden;
}
