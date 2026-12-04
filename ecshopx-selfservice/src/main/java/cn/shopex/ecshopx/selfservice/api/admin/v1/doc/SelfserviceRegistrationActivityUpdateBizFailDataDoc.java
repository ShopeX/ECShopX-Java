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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新报名活动业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SelfserviceRegistrationActivityUpdateBizFailData")
public class SelfserviceRegistrationActivityUpdateBizFailDataDoc {

	@Schema(description = "错误文案：请求体不能为空（body null）/ company_id 无效（JWT）/ 活动ID必填（Locale 消息）/ 活动名称必填 /"
			+ " 开始时间必填 / 开始时间格式无效 / 结束时间必填 / 结束时间格式无效 / 未查询到更新数据（Locale 消息；三联查未命中或 updateById 影响 0 行） /"
			+ " {gift_points,is_allow_duplicate,is_allow_cancel,is_offline_verify,is_need_check,is_white_list} 无效 /"
			+ " {area,show_fields,pics,member_level,enterprise_ids} 无效 / 店铺ID列表无效 / 参数 JSON 无效（query 结构化键） /"
			+ " {activity_id,temp_id,join_limit,gift_points,distributor_id} 无效（query 数字键） / 模板配置异常 / 未知短信模板（后者实际不可达）",
			example = "未查询到更新数据")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
