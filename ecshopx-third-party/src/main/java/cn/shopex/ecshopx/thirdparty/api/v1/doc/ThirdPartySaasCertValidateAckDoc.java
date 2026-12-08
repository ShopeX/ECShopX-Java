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

package cn.shopex.ecshopx.thirdparty.api.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；Shopex 证书反查应答（**HTTP 恒 200**，恒 3 键 res/msg/info，值均为字符串）。
 *
 * <p>成功：{@code {"res":"succ","msg":"","info":""}}；
 * 失败：{@code {"res":"fail","msg":"000001","info":"You have the different ac!"}}。
 *
 * <p>**验签失败不是 HTTP 错误**：证书中心据此判定站点合法性。
 */
@Schema(
		name = "ThirdPartySaasCertValidateAck",
		description = "Shopex 证书反查应答（HTTP 200；res/msg/info 三键，值均为字符串）")
public class ThirdPartySaasCertValidateAckDoc {

	@Schema(
			description = "结果（succ 验签通过 / fail 验签不通过或 certi_ac 缺失）",
			example = "succ",
			allowableValues = {"succ", "fail"})
	public String res;

	@Schema(
			description = "错误码文案（**成功为空串**；失败固定 \"000001\"）",
			example = "")
	public String msg;

	@Schema(
			description = "说明（**成功为空串**；失败固定英文提示）",
			example = "")
	public String info;
}