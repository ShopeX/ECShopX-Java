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
 * 仅 OpenAPI 文档；修改积分升值业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsPointupvaluationUpdateBizFailData")
public class PromotionsPointupvaluationUpdateBizFailDataDoc {

	@Schema(description = "错误文案（本地化/硬编码）：活动ID必填 / 活动ID无效 / 未查询到更新数据（查无/UPDATE 0 行）+ 创建端全部校验文案"
			+ "（活动名称必填 / 时间必填与格式 / 字典序先后 / 升值倍数与上限 / 日期必填与请选择日期 / 触发条件须为 JSON 对象 /"
			+ " 应用场景必填 / 请至少选择一个适用会员 / 数组参数格式不正确 / 活动创建后读取失败 / 数据异常）",
			example = "未查询到更新数据")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}