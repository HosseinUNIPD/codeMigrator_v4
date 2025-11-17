package com.kobil.ssms.codec.asn1.profiles;

import iaik.asn1.ASN;
import iaik.asn1.CON_SPEC;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.asn1.OCTET_STRING;
import iaik.asn1.ObjectID;
import iaik.asn1.SEQUENCE;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;

import com.kobil.ssms.codec.asn1.ConstraintViolationException;

/**
 *  * This class represents a password based encryption container.
 * 
 * 0x7F45	PasswordBasedEncryptionContainerTLV, SEQUENCE, contains required informations about the key derivation. 
 * 		0x9F41  EncryptionType (Byte)
 * 		0x9F42  Data (OCTET STRING)  	
 * 	    0x06	hash function, OID, representing the hash function used to create they key based on the user pw.
 *              Constraint: Only encoded, if encryptionType = T_ENCRYPTION_TYPE_USERPWD
 * 
 * Constraints: 
 * 0x9F41 and 0x9F42 are only encoded as a touple, none of both values can be encoded single.
 * 
 * @author Christian Valentin, Kobil Group
 *
 */
public class PasswordBasedEncryptionContainerTLV extends SEQUENCE{

	/**
	 * number of attributes encoded at max to the sequence, needed for easier encoding and decoding
	 */
	protected static final int NUMBER_OF_ATTRIBUTES = 3;
	
	/**
	 * The key recovery data ( AES.MID(AES.Container) ) is not encrypted.
	 */
	public static final int T_ENCRYPTION_TYPE_UNENCRYPTED = PasswordBasedEncryptionType.UNENCRYPTED.getValue();
	
	/**
	 * The key recovery data ( AES.MID(AES.Container) ) is encrypted with a user password: UserPWD(AES.MID(AES.Container)).
	 */
	public static final int T_ENCRYPTION_TYPE_USERPWD = PasswordBasedEncryptionType.USERPWD.getValue();
	
	/**
	 * tag for the ENCRYPTION_TYPE TLV 
	 */
	public static final int ENCRYPTION_TYPE_TAG = 0x41;
	
	/**
	 * tag for the PBE_CONTAINER TLV 
	 */
	public static final int PBE_CONTAINER_TAG = 0x42;
	
	
	/**
	 * tag for the Data 
	 */
	public static final int DATA_TLV_TAG = 0x45;
	
	/**
	 * OID for the default prf function, in this case with SHA256
	 */
	public static final String DEFAULT_PRF_OID = "2.16.840.1.101.3.4.2.1";
	
	/**
	 * encryptionType tlv, encoded implicitly
	 */
	private OCTET_STRING encryptionType; 
	
	/**
	 * tagged carrier structure for the encryptionType TLV
	 */
	private CON_SPEC taggedEncryptionType;
	
	/**
	 * data TLV, encoded implicitly
	 */
	private OCTET_STRING data;
	
	/**
	 * tagged carrier structure for the data TLV
	 */
	private CON_SPEC taggedData;
	
	/**
	 * Object OID TLV for the prf OID.
	 */
	private ObjectID prfOID;
	
	/**
	 * creating the ASN type
	 */
	private static ASN private_type = new ASN(DATA_TLV_TAG, "PasswordBasedEncryptionContainerTLV",
			ASN.APPLICATION);
	
	/**
	 * registers the PasswordBasedEncryptionContainerTLV ASN type, needed for the en-/decoder
	 */
	static {
		ASN.register(private_type, PasswordBasedEncryptionContainerTLV.class);
	}
	
	/**
	 * empty constructor must be allowed for DERCoder class
	 */
	public PasswordBasedEncryptionContainerTLV(){
		super();
		asnType = private_type;
		this.init();
	}
	
	/**
	 * Constructor, creates the object with all its attributes taken from the parameters. It is used for non userPWD encryption.
	 * @param data
	 * @throws WrongArgumentException 
	 */
	public PasswordBasedEncryptionContainerTLV(byte[] data) throws CodingException {
		this();
		
		if (data==null) {
			throw new CodingException("Data must not be null");
		}			
		
		this.setDataSet(T_ENCRYPTION_TYPE_UNENCRYPTED, data);
	}	
	
	/**
	 * Constructor, creates the object with all its attributes taken from the parameters. 
	 * It is used for userPWD encryption.
	 * This function will set the encryption type to password encrypted. 
	 * @param data
	 * @param _oid
	 * @throws WrongArgumentException 
	 * @throws ConstraintViolationException 
	 */
	public PasswordBasedEncryptionContainerTLV(byte[] data, ObjectID _oid) throws CodingException, ConstraintViolationException{
		this();
		
		if (data==null) {
			throw new CodingException("Data must not be null"); 
		}		
		
		if (_oid==null) {
			throw new IllegalArgumentException("Encryption type "+T_ENCRYPTION_TYPE_USERPWD
					+" needs a non empty hash OID set.");
		}			
		
		this.setDataSet(T_ENCRYPTION_TYPE_USERPWD, data);
		
		this.setPrfOID(_oid);
		
	}
	
	/**
	 * creates the empty objects to allow encoding/decoding at any time
	 */
	private void init() {
		
		this.encryptionType = new OCTET_STRING();
		this.taggedEncryptionType = new CON_SPEC(ENCRYPTION_TYPE_TAG, this.encryptionType, true);
		this.addComponent(this.taggedEncryptionType);
		
		this.data = new OCTET_STRING();
		this.taggedData = new CON_SPEC(PBE_CONTAINER_TAG, this.data, true);
		this.addComponent(this.taggedData);
		
		this.prfOID = new ObjectID("");
		this.addComponent(this.prfOID);
	}
	
	/**
	 * DER encoding the structure and all its attributes.
	 * This method is used by the IAIK DERCoder in case the 
	 * DERCoder.encode method is used.
	 * @throws IOException in case there were errors during the encoding
	 */
	protected void encode(OutputStream os) throws IOException{
	
		//take care, -1 has to be done cause of the 0 index
		int i = NUMBER_OF_ATTRIBUTES - 1;
		
		if(this.getEncryptionType() == T_ENCRYPTION_TYPE_USERPWD){
			while(i >= 0){
				os.write(DerCoder.encode(this.getComponentAt(i--)));
			}
		} else {
			os.write(DerCoder.encode(this.taggedData));
			os.write(DerCoder.encode(this.taggedEncryptionType));
		}
	}
	
	/**
	 * decodes the DER encoded object coming from the input stream.
	 * All attributes are set via there setter method.
	 * @throws IOException in case there were errors during the stream
	 * @throws CodingException in case there were errors during the decoding, usually structural errors of the 
	 *         encoded structure.
	 */
	@Override
	protected void decode(int available, InputStream in) throws CodingException, IOException {
		
		CON_SPEC  cs = (CON_SPEC)DerCoder.decode(in);
		byte[] b = (byte[])cs.getValue();
		
		this.setEncryptionType(new BigInteger(b).intValue());
		
		cs = (CON_SPEC)DerCoder.decode(in);
		b = (byte[])cs.getValue();
		this.setData(b);
		
		if(this.userEncryptionEnabled()) {
			try {
				this.setPrfOID((ObjectID)DerCoder.decode(in));
			} catch (ConstraintViolationException e) {
				//cannot throw the constraint exception due the inheritance rules
				throw new CodingException("Could not set key derivation algorithm OID "+e.getMessage());
			}
		}
	}
	
	/**
	 * returns the complete DER encoded object
	 * @return byte[], DER encoded structure
	 * @throws IOException in case there were errors during the encoding
	 */
	public byte[] getEncoded() throws IOException{
		return DerCoder.encode(this);
	}
	
	/**
	 * Sets the touple of encryptionType and data.
	 * If the structure is changed, check the setComponent indices.
	 * @param encryptionType
	 * @param data
	 * @throws WrongArgumentException 
	 */
	public void setDataSet(int encryptionType, byte[] data) throws CodingException {
		this.setEncryptionType(encryptionType);
		this.setData(data);
	}
	
	/**
	 * Returns the encryption type as String value.
	 * If no value for the encryption type is set (null, empty string)
	 * the function returns null.
	 * @return
	 */
	public int getEncryptionType(){
		if(this.encryptionType == null || ((byte[])this.encryptionType.getValue()).length <= 0){
			return -1;
		}
		return new BigInteger((byte[])encryptionType.getValue()).intValue();
	}	
	
	/**
	 * Returns the data as byte array.
	 * If the encrypted key recovery data are empty, the function
	 * returns null.
	 * @return
	 */
	public byte[] getData(){
		byte[] result = (byte[])data.getValue();
		if(result.length <= 0){
			return null;
		}
		return result;
	}
	
	/**
	 * sets the encryption type.
	 * not public to avoid single setting that is not possible by definition.
	 * this value can only be set in combination with data.
	 * @param _encType
	 */
	void setEncryptionType(int _encType) throws CodingException {
		
		if(_encType > 255 || _encType < 0){
			throw new CodingException("Unsupported encType (leaving byte range "+_encType);
		}
		
		this.encryptionType = new OCTET_STRING(new byte[]{(byte)_encType});
		this.taggedEncryptionType = new CON_SPEC(ENCRYPTION_TYPE_TAG, this.encryptionType, true);
		this.setComponent(0, this.taggedEncryptionType);
	}
	
	/**
	 * sets the data.
	 * not public to avoid single setting that is not possible by definition.
	 * this value can only be set in combination with encryption type.
	 * @param data
	 */
	void setData(byte[] data){
		this.data = new OCTET_STRING(data);
		this.taggedData = new CON_SPEC(PBE_CONTAINER_TAG, this.data, true);
		this.setComponent(1, this.taggedData);
	}

	public ObjectID getPrfOID() {
		return prfOID;
	}

	private void setPrfOID(ObjectID _prfOID) throws ConstraintViolationException {
		if(!this.userEncryptionEnabled()) {
			throw new ConstraintViolationException("Key derivation algorithmID cannot be set if the encryption type is unencrypted.");
		}
		this.prfOID = _prfOID;
		this.setComponent(2, this.prfOID);
	}
	
	void setPrfOID(String _prfOID) throws ConstraintViolationException{
		this.setPrfOID(new ObjectID(_prfOID));
	}
	
	/** 
	 * Helper function to determine the user encryption type.
	 * The setting of some attributes depends on the encryption type. 
	 * @return	false, if the encryption type value is null or not equal T_ENCRYPTION_TYPE_USERPWD
	 * 			true otherwise
	 */
	boolean userEncryptionEnabled(){
		
		if(encryptionType == null) { 
			return false;
		}
		
		BigInteger tmp = new BigInteger((byte[])this.encryptionType.getValue());
		if(tmp.intValue() != T_ENCRYPTION_TYPE_USERPWD){
			return false;
		}
		return true;
	}
}
