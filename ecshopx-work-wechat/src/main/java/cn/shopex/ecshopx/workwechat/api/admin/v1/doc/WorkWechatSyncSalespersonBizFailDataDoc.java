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
 * 仅 OpenAPI 文档；同步成员到导购业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200；ResourceException 走 resource=DINGO 缺省 422）。
 */
@Schema(name = "WorkWechatSyncSalespersonBizFailData")
public class WorkWechatSyncSalespersonBizFailDataDoc {

	@Schema(description = "错误文案：企微成员{name}所属主部门尚未绑定店铺，无法同步 / 当前手机号已经已绑定为管理员（文案原样「已经已」）/ 当前手机号已经已绑定为核销员 / 当前手机号已经已绑定 / 未查询到更新数据 / 更新的人员不存在 / 同步导购数据失败 / 企业微信错误: errcode={code}, errmsg={msg}（user/get・user/list 业务失败）/ 企业微信接口调用失败 / 企业微信 access_token 不可用，请检查配置", example = "当前手机号已经已绑定为管理员")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（resource=DINGO 缺省；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
