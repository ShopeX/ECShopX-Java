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
 * 仅 OpenAPI 文档；附近退货点 data（恒 2 键 total_count/list；DistributorAftersalesAddressReadService.getNearAftersalesLocation）。行=offlineNearColumnsBase 22 列（return_type 恒 offline）+ **条件 distance**（lng/lat 均传且非 0 → SQL haversine 公里 Double，distance ASC；否则无 distance 键，created DESC）。contact/mobile 解密明文 + 语言覆盖/*_lang（同 DistributionAftersaleAddressRow）。distributor_name 非空 → 内存过滤（关联店名含关键词或 address 含关键词）且 total_count=过滤后条数；否则 SQL 全量 count。头店（offline_aftersales=1，指定 id 或总店）无 → 空；关联店集合（offline_aftersales_distributor_id JSON/CSV + 本店 offline_aftersales_self 开启）为空 → 空。
 */
@Schema(name = "DistributionNearAftersalesData")
public class DistributionNearAftersalesDataDoc {

	@Schema(description = "总条数（无 name 过滤为 SQL count；有过滤为过滤后条数）", example = "1")
	public Long total_count;

	@Schema(description = "退货点行数组（22 键 + 条件 distance + 条件 *_lang；结构见 DistributionNearAftersalesRow）")
	@ArraySchema(schema = @Schema(implementation = DistributionNearAftersalesRowDoc.class))
	public List<Object> list;
}
