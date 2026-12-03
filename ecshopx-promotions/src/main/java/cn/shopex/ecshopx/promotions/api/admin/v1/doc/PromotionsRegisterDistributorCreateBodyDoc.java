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
import java.util.List;

/**
 * 仅 OpenAPI 文档；注册促销分销商请求体（POST /register/distributor，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 RegisterController.createRegister + RegisterDistributorCreateService.createRegister → persistRegisterPromotion（@Transactional，
 * 与保存注册引导营销共用校验/落库；差异：**register_type 缺省补 "distributor"**、is_open 不自动补键）。
 */
@Schema(name = "PromotionsRegisterDistributorCreateBody")
public class PromotionsRegisterDistributorCreateBodyDoc {

	@Schema(description = "广告标题（**必填非空**：null/空白/字符串 \"0\"/数字 0 → 422「请填写广告标题」；键存在即写列（null → \"\"）；写多语言表）",
			example = "注册有礼", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object ad_title;

	@Schema(description = "广告图 URL（**is_open 宽松为真时必填**：null/空白/\"0\"/0 → 422「请选择广告图」；键存在且有效才写列；写多语言表）",
			example = "https://cdn.example.com/ad.jpg")
	public Object ad_pic;

	@Schema(description = "是否开启（可选；**键缺失控制器补 \"false\"**；存储归一：bool → \"true\"/\"false\"、整数值数字 → 十进制字符串、其他原样 trim；"
			+ "宽松真判定：非 0 数字/非空非 \"0\" 字符串/非空集合・Map → 真）",
			example = "true")
	public Object is_open;

	@Schema(description = "注册类型（可选；**缺失/无效控制器补 \"distributor\"**；有效值才写列；distributor 触发分销商关联重建）",
			example = "distributor")
	public String register_type;

	@Schema(description = "配置记录 ID（可选；有效值 → 更新（非数字 → 422「参数 id 格式不正确」；id+company 查无 → 422「未查询到更新数据」）；缺失/无效 → 新建）",
			example = "1")
	public Object id;

	@Schema(description = "赠送参数（可选；键存在才写列：对象/数组/JSON 字符串序列化；标量序列化为 JSON 字符串；非法 JSON → 422「促销方案格式错误」）",
			example = "{\"point\":10}")
	public Object promotions_value;

	@Schema(description = "注册引导跳转路径（可选；**恒写列**：null → \"[]\"；须对象/数组（或对应 JSON 字符串），标量/非法 → 422「跳转路径格式错误」）",
			example = "[]")
	public Object register_jump_path;

	@Schema(description = "分销商 ID 列表（**register_type=distributor 时必填非空**否则 422「请选择分销商」；数组/JSON 数组，元素须可解析 Long 否则 422「分销商 ID 列表格式不正确」；"
			+ "全删重建 distributor_promotions（promotion_type=register））",
			example = "[5,6]")
	public List<Object> distributor_id;

	@Schema(description = "多语言语言标签（可选；RequestCountryCode.resolve；决定 ad_title/ad_pic 多语言写读表后缀）", example = "zh-CN")
	public String country_code;
}
