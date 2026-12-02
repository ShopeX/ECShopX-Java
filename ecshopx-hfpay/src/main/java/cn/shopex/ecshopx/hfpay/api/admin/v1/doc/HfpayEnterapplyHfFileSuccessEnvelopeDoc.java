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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；汇付文件上传成功信封（标准 ApiResult，HfpayEnterapplyController.hfFile）。
 * 证据：{@code HfpayHfFileFacadeService.upload}——data = 汇付 file01 解密响应 Map 透传 + attach_no。
 * 代码读取的固定键：resp_code（C00000/C00001/C00002 视为成功，其余 → ResourceException(resp_desc)）、resp_desc（失败文案来源）；
 * attach_no 本地生成（yyyyMMddHHmmss + 5 位随机 10000–99999，{@code HfpayAttachNoGenerator}）。
 * **其余键为汇付响应透传**（{@code HfPayCfcaKernelService.decryptResponseCheckValue} 解密 JSON 原样返回，键名由汇付侧决定，代码未逐一读取）。
 * 副作用：同步第三方调用（HTTPS multipart + PKCS7 签名/验签解密）；证书文件 MD5 差异时本地同步写入；类级 @ShopLog 写操作员日志；无 DB 写。
 */
@Schema(name = "HfpayEnterapplyHfFileSuccessEnvelope")
public class HfpayEnterapplyHfFileSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "上传结果（汇付解密响应透传 + attach_no）")
	public HfpayEnterapplyHfFileDataDoc data;

	@Schema(
			name = "HfpayEnterapplyHfFileData",
			description = "固定键 resp_code/resp_desc/attach_no；其余键为汇付 file01 解密响应透传（键名由汇付侧决定）")
	public static class HfpayEnterapplyHfFileDataDoc {

		@Schema(description = "汇付响应码（成功 C00000/C00001/C00002）", example = "C00000")
		public String resp_code;

		@Schema(description = "汇付响应描述（失败时作为包装 422 文案；null 时回落「汇付接口返回失败」）", nullable = true)
		public String resp_desc;

		@Schema(description = "附件编号（本地生成：yyyyMMddHHmmss + 5 位随机；后续开户接口引用）", example = "2026010112000012345")
		public String attach_no;
	}
}