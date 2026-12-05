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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 用户券记录（{@code UserDiscountUserRecordDetailAssembler.toDetailMap} 19 键）。
 * 用于用户券详情 data.detail。rel_shops_ids/rel_item_ids：空白或字面 all（忽略大小写）→ **字符串 "all"**，
 * 否则 CSV 拆分（rel_shops_ids 取正 Long，rel_item_ids 取字符串）；use_condition JSON 解析失败/空白 → 原值透传；
 * is_valid=布尔（status=1 且 begin_date≤now 且 end_date>now，null 日期视为不限制）。
 */
@Schema(name = "KaquanFrontUserCardRecord", description = "用户券记录 19 键")
public class KaquanFrontUserCardRecordDoc {

	@Schema(description = "用户券记录 ID", example = "1001")
	public Long id;

	@Schema(description = "用户 ID", example = "101")
	public Long user_id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "券模板 ID", example = "1", nullable = true)
	public Long card_id;

	@Schema(description = "券码", example = "900123456789", nullable = true)
	public String code;

	@Schema(description = "券状态（1 未使用 / 2 已核销 / 4 部分使用 / 10 兑换券已锁定商品）", example = "1", nullable = true)
	public Integer status;

	@Schema(description = "卡券类型（cash/discount/money/gift/new_gift）", example = "cash", nullable = true)
	public String card_type;

	@Schema(description = "有效期开始（epoch 秒）", example = "1780848000", nullable = true)
	public Integer begin_date;

	@Schema(description = "有效期结束（epoch 秒）", example = "1783526400", nullable = true)
	public Integer end_date;

	@Schema(description = "券名称", example = "满减券", nullable = true)
	public String title;

	@Schema(description = "折扣（库存百分比原值）", example = "0", nullable = true)
	public Integer discount;

	@Schema(description = "起用金额（分）", example = "10000", nullable = true)
	public Integer least_cost;

	@Schema(description = "减免金额（分）", example = "1000", nullable = true)
	public Integer reduce_cost;

	@Schema(description = "使用场景（SELF 自助核销 / SWEEP 扫码 / ONLINE 等；库值）", example = "ONLINE", nullable = true)
	public String use_scenes;

	@Schema(description = "适用微信门店：字符串 \"all\"（空白/all）或正 Long 数组", example = "all")
	public Object rel_shops_ids;

	@ArraySchema(arraySchema = @Schema(description = "适用店铺 ID 列表（CSV 拆分字符串）"))
	public List<String> rel_distributor_ids;

	@Schema(description = "适用商品：字符串 \"all\"（空白/all）或字符串数组", example = "all")
	public Object rel_item_ids;

	@Schema(description = "使用条件（库 JSON 解析值；空白/非法 JSON → 原字符串透传）", nullable = true)
	public Object use_condition;

	@Schema(description = "是否当前可用（status=1 且未到期未过期；布尔）", example = "true")
	public Boolean is_valid;
}