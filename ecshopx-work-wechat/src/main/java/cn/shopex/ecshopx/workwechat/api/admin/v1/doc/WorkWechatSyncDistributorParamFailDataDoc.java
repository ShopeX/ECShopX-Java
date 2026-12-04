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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；同步部门到店铺参数失败 data（message + status_code 400，无 code 键；HTTP 仍 200；方法级 DINGO_400）。
 */
@Schema(name = "WorkWechatSyncDistributorParamFailData")
public class WorkWechatSyncDistributorParamFailDataDoc {

	@Schema(description = "错误文案：参数格式错误（department_id 非法 JSON/标量/元素非对象；distributor_id 非整数）/ 部门 id 无效（元素 id 缺失/≤0/非整数）", example = "参数格式错误")
	public String message;

	@Schema(description = "嵌入状态码，固定 400（方法级 DINGO_400；HTTP 仍为 200）", example = "400")
	public Integer status_code;
}
