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
 * 仅 OpenAPI 文档；自配送员店铺列表 data 命中形态（恒 2 键 list/total_count Long）。链路：operator ids → self_delivery_staff 账号（≤500，created DESC）→ distributor_ids JSON 收集店铺 id 集合 → 店铺查询（LIMIT 100，created DESC + distributor_id ASC）。行=原始 toApiRow 73 键（**mobile/contact 已解密明文**；rate Integer/is_* 未归一，无格式化）+ 条件 *_lang 8 种。无店铺 id 集合 → {list:[],total_count:0}。
 */
@Schema(name = "DistributionSelfDeliveryShopsData")
public class DistributionSelfDeliveryShopsDataDoc {

	@Schema(description = "店铺行数组（原始 73 键 + 条件 *_lang；见 DistributionRawDistributorInfoRow，本路径 mobile/contact 解密）")
	@ArraySchema(schema = @Schema(implementation = DistributionRawDistributorInfoRowDoc.class))
	public List<Object> list;

	@Schema(description = "店铺总数（count 可大于返回的 100 条上限）", example = "1")
	public Long total_count;
}
