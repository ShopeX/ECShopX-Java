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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；取消报名记录**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（i18n messages_zh_CN.properties，按校验顺序）：
 * <ul>
 *   <li>**请指定报名记录ID** —— record_id 解析为 0（缺失/空白/非数字/字面 "0"）</li>
 *   <li>**报名记录不存在** —— 按 (record_id, user_id) 查无（**不区分公司**）</li>
 *   <li>**报名状态不能取消** —— status 不是 pending / passed</li>
 *   <li>**活动不允许取消** —— activity_id 为空或 0、活动查无、或 is_allow_cancel 为空/0</li>
 *   <li>**未查询到更新数据** —— UPDATE 影响 0 行或回读为空</li>
 * </ul>
 */
@Schema(
		name = "SelfserviceFrontCancelRecordBizFailEnvelope",
		description = "取消报名记录业务失败信封（HTTP 200，data.status_code=422）")
public class SelfserviceFrontCancelRecordBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SelfserviceFrontCancelRecordBizFailDataDoc data;

	@Schema(name = "SelfserviceFrontCancelRecordBizFailData")
	public static class SelfserviceFrontCancelRecordBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "报名状态不能取消")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}