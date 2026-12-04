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
 * 仅 OpenAPI 文档；客户联系回调失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 * 注意：签名/解密失败**不报错**（返回 200 空体）；仅配置缺失/无效与内部异常走此形态。
 */
@Schema(name = "WorkWechatCustomerNotifyBizFailData")
public class WorkWechatCustomerNotifyBizFailDataDoc {

	@Schema(description = "错误文案：您还没有配置企业微信信息！（corpid 索引无配置）/ 企业微信配置无效（JSON 非法或 agents/customer 缺失）/ error.（其他内部异常，含好友关系落库失败）", example = "您还没有配置企业微信信息！")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
