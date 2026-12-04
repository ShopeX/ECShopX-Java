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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；供应商入驻业务/参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "SupplierRegisterBizFailData")
public class SupplierRegisterBizFailDataDoc {

	@Schema(description = "错误文案：请求体不能为空（body null）/ company_id 无效 / operator_id 无效（JWT）/供应商名称必填 / 联系人必填 / 请输入手机号 / 营业执照有误(图片地址过长) / 请上传企微二维码 / 请输入客服电话 / 请输入银行名称 / 请输入银行账号/ 供应商名称不能重复（同名属他人）/ 未查询到更新数据（覆盖更新 0 行）",
			example = "供应商名称必填")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
