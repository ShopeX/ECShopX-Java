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
 * 仅 OpenAPI 文档；大转盘配置保存请求体（@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖；activity_type 强制 wheel、cost_type 强制 2（积分）、area_id=0（新建）。
 * id 缺失/空白/0 → 新建；否则编辑（**begin_time 创建后不可改（强制沿用库内）、cost_value 编辑冻结（库内值）**；
 * 已结束（now≥end）不可编辑；config_version 乐观锁必填且须等于库内值，UPDATE WHERE 带版本，0 行 → 冲突文案）。
 */
@Schema(name = "PromotionsTurntableConfigSetBody")
public class PromotionsTurntableConfigSetBodyDoc {

	@Schema(description = "活动 ID（可选；缺失/空白/0（Number 0 或字符串 0）→ **新建**；否则编辑：非数字/≤0 → 422「活动ID格式错误」，"
			+ "id+company 查无 → 422「未查询到更新数据」）", example = "1")
	public Object id;

	@Schema(description = "开始时间（**必填**；Unix 秒整数或可 parse 字符串（**无日期字符串支持**）；缺失 → 422「请检查配置，必填项不能为空」；"
			+ "非法 → 422「开始或结束时间格式错误」；begin≥end → 422；**编辑时忽略传值、沿用库内 begin（再校验 begin<end）**）",
			example = "1765332000", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object begin_time;

	@Schema(description = "结束时间（**必填**，格式同 begin；**须 > 当前时间**否则 422「结束时间必须大于当前时间」；begin≥end → 422「错误，开始时间不能大于等于结束时间」）",
			example = "1765418400", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object end_time;

	@Schema(description = "单次抽奖消耗积分（**必填 >0 整数**；缺失/空白 → 422「请检查配置，必填项不能为空」；非数字 → 422「开始或结束时间格式错误」（复用时间解析）；"
			+ "≤0 → 422「抽奖消耗积分必须大于0」；**编辑时冻结：校验通过后仍写库内原值**）",
			example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object cost_value;

	@Schema(description = "活动总抽奖次数上限（**必填非负整数**，0=不限；缺失/空白 → 422「请检查配置，必填项不能为空」；非数字 → 422「数值字段格式错误」；"
			+ "负数 → 422「limit_total 须为非负整数」；limit_total>0 且 limit_day>limit_total → 422「每日次数不得大于总次数」）",
			example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object limit_total;

	@Schema(description = "每日抽奖次数上限（**必填非负整数**，0=不限；校验同 limit_total（负数文案 limit_day 须为非负整数））",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object limit_day;

	@Schema(description = "奖项数组（**必填非空**；数组或 JSON 数组字符串；顶层空 → 422「请检查配置，必填项不能为空」；"
			+ "非法 JSON/非数组/元素非对象 → 422「奖项数据格式错误」；元素校验见 PromotionsTurntableConfigSetPrize，"
			+ "范围类错误以「; 」连接透传（如 奖项[0]: name 不超过5字 / 概率之和不得大于 100），必填类错误统一折叠为「请检查配置，必填项不能为空」）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public java.util.List<PromotionsTurntableConfigSetPrizeDoc> prize_data;

	@Schema(description = "配置版本（**编辑必填正整数**且须等于库内值；缺失/非法/≤0 → 422「请检查配置，必填项不能为空」；"
			+ "不等或 UPDATE 0 行 → 422「活动配置已被他人修改，请刷新后重试」；新建忽略）", example = "1")
	public Object config_version;

	@Schema(description = "活动名称（可选；null → 空串；写多语言表）", example = "双12大转盘")
	public String activity_name;

	@Schema(description = "模板配置（可选；原样字符串落库（Object.toString），不校验 JSON；可 null）", example = "{\"gameConfig\":{}}")
	public Object activity_template_config;

	@Schema(description = "活动说明（可选；可 null；写多语言表）", example = "转盘抽奖")
	public String intro;

	@Schema(description = "创建时间（可选 Unix 秒整数；**仅新建生效**（缺省 now）；非数字 → 422「数值字段格式错误」；编辑忽略）", example = "1764806400")
	public Object created;

	@Schema(description = "更新时间（可选 Unix 秒整数；仅新建生效（缺省 now）；**编辑强制 now**；非数字 → 422「数值字段格式错误」）", example = "1764892800")
	public Object updated;

	@Schema(description = "多语言语言标签（可选；非空优先于请求头语言；决定 activity_name/intro 多语言写表后缀）", example = "zh-CN")
	public String country_code;
}
