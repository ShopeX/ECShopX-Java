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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；额外积分详情行（ExtraPointActivityCreateService.entityToResponseMap:677-751，16 键基础 + 条件 storeLists）。
 * 类型证据 ExtraPointActivity 域。时间四键为 **yyyy-MM-dd HH:mm:ss 字符串（系统时区）**，null 保持 null。
 * trigger_condition JSON Map（空/非法 → {}）；condition_type 双层 JSON 解码（字符串再解一次；非法原样 trim 串；空 null）；
 * valid_grade JSON 数组（空/非法 []）；shop_ids all/空 → []，否则逗号切分保留空段；
 * activity_status 展示态（非 valid → end；begin>now → ready；end>now → processing；否则 end）；is_forever=end==5000000000。
 */
@Schema(name = "PromotionsExtraPointInfoRow")
public class PromotionsExtraPointInfoRowDoc {

	@Schema(description = "活动 ID", example = "1")
	public Long activity_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "活动类型（缺省 shop）", example = "shop")
	public String type;

	@Schema(description = "活动名称", example = "额外积分")
	public String title;

	@Schema(description = "触发条件（JSON Map；空/非法 → {}）", example = "{}")
	public Object trigger_condition;

	@Schema(description = "条件值（积分倍数等，可 null）", example = "2")
	public Integer condition_value;

	@Schema(description = "条件类型（双层 JSON 解码；空 null；非法原样字符串）", example = "null")
	public Object condition_type;

	@Schema(description = "会员等级数组（JSON 解析；空/非法 []）", example = "")
	public java.util.List<Object> valid_grade;

	@Schema(description = "适用店铺（DB 字符串；null → 空串）", example = "0")
	public String use_shop;

	@Schema(description = "店铺分段（all/空 → []；否则逗号切分保留空段）", example = "")
	public java.util.List<String> shop_ids;

	@Schema(description = "开始时间（yyyy-MM-dd HH:mm:ss 字符串，系统时区；可 null）", example = "2026-12-10 00:00:00")
	public String begin_time;

	@Schema(description = "结束时间（同格式；可 null）", example = "2026-12-13 00:00:00")
	public String end_time;

	@Schema(description = "创建时间（同格式；可 null）", example = "2026-12-04 08:00:00")
	public String created;

	@Schema(description = "更新时间（同格式；可 null）", example = "2026-12-04 08:00:00")
	public String updated;

	@Schema(description = "展示状态（ready 未开始 / processing 进行中 / end 已结束或失效）", example = "processing")
	public String activity_status;

	@Schema(description = "是否永久（end_time==5000000000）", example = "false")
	public Boolean is_forever;

	@Schema(description = "【条件键】店铺行数组（shop_ids 含非0店铺 → formatStoreRow 全字段+selfDeliveryRule；非 loose-empty 但过滤后空 → []；loose-empty 不含此键）", example = "")
	public java.util.List<cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAdminListRowDoc> storeLists;

}
