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
 * 仅 OpenAPI 文档；校验域名文件参数/占用失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 */
@Schema(name = "WorkWechatDomainVerifyBizFailData")
public class WorkWechatDomainVerifyBizFailDataDoc {

	@Schema(description = "错误文案：company_id 缺失或无效 / operator_id 缺失或无效（JWT）/ 请选择上传文件 / 上传文件只支持 txt 格式 / 上传文件过大（>5000 字节）/ 不允许的文件名（非 [a-zA-Z0-9_]{10,50}.txt）/ 读取上传文件失败 / 验证文件名已被占用（他企同名）/ 未查询到更新数据（更新 0 行）", example = "不允许的文件名")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
