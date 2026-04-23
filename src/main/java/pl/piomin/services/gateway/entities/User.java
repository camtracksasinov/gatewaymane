package pl.piomin.services.gateway.entities;
//Decompiled by Procyon v0.5.30

//

import java.io.Serializable;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "users")
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
@XmlRootElement
public class User implements Serializable {
	private static final long serialVersionUID = 1L;
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Basic(optional = false)
	@Column(name = "userid")
	private Integer userid;
	@Column(name = "username")
	private String username;
	@JsonIgnore
	@Column(name = "enabled")
	private Boolean enabled;
	@Column(name = "lls")
	private String lls;

	public Integer getUserid() {
		return userid;
	}

	public void setUserid(Integer userid) {
		this.userid = userid;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public Boolean getEnabled() {
		return enabled;
	}

	public void setEnabled(Boolean enabled) {
		this.enabled = enabled;
	}

	public String getLls() {
		return lls;
	}

	public void setLls(String lls) {
		this.lls = lls;
	}

	@Override
	public int hashCode() {
		int hash = 0;
		hash += ((this.userid != null) ? this.userid.hashCode() : 0);
		return hash;
	}

	@Override
	public boolean equals(final Object object) {
		if (!(object instanceof User)) {
			return false;
		}
		final User other = (User) object;
		return (this.userid != null || other.userid == null)
				&& (this.userid == null || this.userid.equals(other.userid));
	}

	@Override
	public String toString() {
		return "com.camtrack.entities.User[ userid=" + this.userid + " ]";
	}
}
