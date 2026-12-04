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
 * 仅 OpenAPI 文档；同步部门到店铺业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200；ResourceException 走 resource=DINGO 缺省 422）。
 */
@Schema(name = "WorkWechatSyncDistributorBizFailData")
public class WorkWechatSyncDistributorBizFailDataDoc {

	@Schema(description = "错误文案：请至少选择一个部门（department_id 空白）/ distribution 店铺创建・更新服务校验文案（如店铺名/手机号校验，随店铺服务）", example = "请至少选择一个部门")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（resource=DINGO 缺省；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
