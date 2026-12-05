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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 付费会员等级行（front VipGradeController.getGradeList → vip_grade_list）。
 * 证据：{@code VipGradeListQueryService.listVipGradesForWxappMembercardGrades}——仅 is_disabled=false，
 * 第 1 页每页 100 条 created 升序；toRowMap 15 键，**无 voucher_package**（区别 admin 列表端）；
 * **本端点不做 price_list 非零价格过滤**（区别 /wxapp/vipgrades/list、/newlist 的 applyVipGradePriceListFilter）。
 * price_list/privileges 库 JSON 列解析（null/空白/非法 → null）；external_id null → ""。
 */
@Schema(name = "KaquanFrontVipGradeRow", description = "付费会员等级行（15 键；无券包摘要）")
public class KaquanFrontVipGradeRowDoc {

	@Schema(description = "付费会员等级 ID", example = "1")
	public Long vip_grade_id;

	@Schema(description = "公司 ID", example = "38")
	public Integer company_id;

	@Schema(description = "等级名称", example = "黄金会员")
	public String grade_name;

	@Schema(description = "等级类型（实体默认 vip；另有 svip）", example = "vip")
	public String lv_type;

	@Schema(description = "是否默认等级（布尔）", example = "false")
	public Boolean default_grade;

	@Schema(description = "是否禁用（本端点恒 false，仅查未禁用行）", example = "false")
	public Boolean is_disabled;

	@Schema(description = "会员卡背景图 URL", nullable = true)
	public String background_pic_url;

	@Schema(description = "等级说明", nullable = true)
	public String description;

	@Schema(description = "价格列表（库 JSON 数组解析；null/空白/非法 → null；元素已知键 name（购买端 card_type 匹配）/price（元，购买端 *100 转分）/day（天数）/desc（档位说明）；其余存储键透传；**grades 端点不过滤零价格项，list/newlist 过滤 price 非真值项**）",
			example = "[{\"name\":\"month\",\"price\":9.9,\"day\":30,\"desc\":\"月度卡\"}]", nullable = true)
	public Object price_list;

	@Schema(description = "等级权益（库 JSON 列解析；null/空白/非法 → null；写入端归一键 discount（0 或 100-折数*10）/discount_desc（折数字符串，缺省 \"10\"）；其余存储键透传）",
			example = "{\"discount\":0,\"discount_desc\":\"10\"}", nullable = true)
	public Object privileges;

	@Schema(description = "创建时间（epoch 秒；列表按此升序）", example = "1780848000")
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000")
	public Integer updated;

	@Schema(description = "导购标题", nullable = true)
	public String guide_title;

	@Schema(description = "是否默认（布尔，实体默认 false）", example = "false")
	public Boolean is_default;

	@Schema(description = "外部 ID（null → 空串）", example = "")
	public String external_id;
}