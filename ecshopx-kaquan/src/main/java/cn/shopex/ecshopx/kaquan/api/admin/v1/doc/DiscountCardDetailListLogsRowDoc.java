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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；卡券使用明细行（is_use truthy 分支）。
 * 证据：{@code DiscountCardDetailListService.logsRowToMap}——kaquan_user_discount_logs 13 固定键；
 * used_time 由 epoch 秒格式化为 yyyy-MM-dd HH:mm:ss（系统时区），null → null。
 * username/mobile 为日志行快照；x-datapass-block 头/query 非空时脱敏（「无」不脱敏）。
 */
@Schema(name = "DiscountCardDetailListLogsRow", description = "卡券使用明细行（kaquan_user_discount_logs 13 固定键）")
public class DiscountCardDetailListLogsRowDoc {

	@Schema(description = "日志 ID", example = "1")
	public Long id;

	@Schema(description = "会员用户 ID（可为 null）", example = "10")
	public Long user_id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "手机号（日志快照；x-datapass-block 时脱敏）", example = "13800000000")
	public String mobile;

	@Schema(description = "会员姓名（日志快照；x-datapass-block 时脱敏）", example = "张三")
	public String username;

	@Schema(description = "卡券模板 ID", example = "433")
	public Long card_id;

	@Schema(description = "券码", example = "C433")
	public String code;

	@Schema(description = "卡券名", example = "新人兑换券")
	public String title;

	@Schema(description = "卡券类型", example = "new_gift")
	public String card_type;

	@Schema(description = "核销店铺名（缺省微商城）", example = "旗舰店")
	public String shop_name;

	@Schema(description = "核销时间（yyyy-MM-dd HH:mm:ss 系统时区；null → null）", example = "2026-12-02 12:00:00")
	public String used_time;

	@Schema(description = "使用状态（实体默认 consume）", example = "consume")
	public String used_status;

	@Schema(description = "核销关联订单号", example = "2026120200001")
	public String used_order;
}