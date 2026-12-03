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
 * 仅 OpenAPI 文档；保存注册引导营销业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsRegisterConfigSaveBizFailData")
public class PromotionsRegisterConfigSaveBizFailDataDoc {

	@Schema(description = "错误文案（本地化）：请填写广告标题（ad_title null/空白/\"0\"/0）/ 请选择广告图（is_open 宽松真且 ad_pic 空）/"
			+ " 参数 id 格式不正确 / 未查询到更新数据（id+company 查无）/ 促销方案格式错误 / 跳转路径格式错误 /"
			+ " 请选择分销商（distributor 类型列表空）/ 分销商 ID 列表格式不正确（元素非 Long）",
			example = "请填写广告标题")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}